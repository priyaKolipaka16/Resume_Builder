package com.smarthire.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarthire.dto.ResumeResponse;
import com.smarthire.entity.Resume;
import com.smarthire.entity.User;
import com.smarthire.exception.ApiException;
import com.smarthire.repository.ResumeRepository;
import com.smarthire.util.SectionExtractor;
import com.smarthire.util.SkillExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class ResumeService {
    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);
    private static final String PDF_TYPE = "application/pdf";
    private static final String DOCX_TYPE = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final ResumeRepository resumes;
    private final AuthService authService;
    private final ResumeTextExtractor extractor;
    private final ObjectMapper mapper;
    private final Path uploadDir;
    private final long maxBytes;

    public ResumeService(ResumeRepository resumes, AuthService authService, ResumeTextExtractor extractor,
                         ObjectMapper mapper,
                         @Value("${app.upload.dir}") String uploadDir,
                         @Value("${app.upload.max-bytes}") long maxBytes) {
        this.resumes = resumes;
        this.authService = authService;
        this.extractor = extractor;
        this.mapper = mapper;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxBytes = maxBytes;
    }

    public ResumeResponse upload(Long userId, MultipartFile file) {
        User user = authService.requireUser(userId);
        if (!user.isPhoneVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Verify your phone number before uploading a resume.");
        }
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a PDF or DOCX file to upload.");
        }
        if (file.getSize() > maxBytes) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "File is too large. The maximum size is 5 MB.");
        }

        String original = sanitiseName(file.getOriginalFilename());
        String ext = extensionOf(original);
        if (!ext.equals("pdf") && !ext.equals("docx")) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF and DOCX files are supported.");
        }

        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The file could not be read. Try uploading it again.");
        }
        if (!looksLike(ext, data)) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The file content does not match a " + ext.toUpperCase(Locale.ROOT) + " file.");
        }

        String storedName = UUID.randomUUID() + "." + ext;
        Path target = uploadDir.resolve(storedName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file name.");
        }
        try {
            Files.createDirectories(uploadDir);
            Files.write(target, data);
        } catch (IOException ex) {
            log.error("Could not store uploaded resume: {}", ex.getClass().getSimpleName());
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "The file could not be saved. Please try again.");
        }

        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setStoredFilename(storedName);
        resume.setOriginalFilename(original);
        resume.setContentType(ext.equals("pdf") ? PDF_TYPE : DOCX_TYPE);
        resume.setSizeBytes(data.length);

        String message;
        try {
            String text = extractor.extract(data, ext);
            if (text.isBlank()) {
                resume.setParseStatus("EMPTY");
                message = "We could not find any text in this file. If it is a scanned image, upload a text-based PDF or a DOCX.";
            } else {
                List<String> skills = new ArrayList<>(SkillExtractor.extract(text));
                Map<String, List<String>> sections = SectionExtractor.extract(text);
                resume.setParseStatus("PARSED");
                resume.setExtractedSkills(toJson(skills));
                resume.setExtractedSections(toJson(sections));
                message = skills.isEmpty()
                        ? "We read your resume but did not recognise any skills from our list. Add a clear Skills section and upload again."
                        : "We found " + skills.size() + " skills in your resume.";
            }
        } catch (IOException | RuntimeException ex) {
            log.warn("Resume parsing failed: {}", ex.getClass().getSimpleName());
            resume.setParseStatus("FAILED");
            message = "We could not read this file. It may be password-protected or damaged. Try exporting it again.";
        }
        return toResponse(resumes.save(resume), message);
    }

    public ResumeResponse latest(Long userId) {
        Resume r = resumes.findFirstByUserIdOrderByUploadedAtDescIdDesc(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No resume uploaded yet."));
        return toResponse(r, null);
    }

    public List<String> readSkills(Resume resume) {
        if (resume.getExtractedSkills() == null) return List.of();
        try {
            return mapper.readValue(resume.getExtractedSkills(), new TypeReference<List<String>>() {});
        } catch (JsonProcessingException ex) {
            return List.of();
        }
    }

    private ResumeResponse toResponse(Resume r, String message) {
        Map<String, List<String>> sections = new LinkedHashMap<>();
        if (r.getExtractedSections() != null) {
            try {
                sections = mapper.readValue(r.getExtractedSections(), new TypeReference<Map<String, List<String>>>() {});
            } catch (JsonProcessingException ignored) {
                // leave sections empty
            }
        }
        return new ResumeResponse(r.getId(), r.getOriginalFilename(), r.getSizeBytes(), r.getParseStatus(),
                message, r.getUploadedAt().toString(), readSkills(r), sections);
    }

    private String toJson(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialise resume data", ex);
        }
    }

    private static String sanitiseName(String name) {
        if (name == null) return "resume";
        String base = name.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        base = base.replaceAll("[^A-Za-z0-9._ -]", "_");
        if (base.length() > 120) base = base.substring(base.length() - 120);
        return base.isBlank() ? "resume" : base;
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean looksLike(String ext, byte[] d) {
        if (d.length < 5) return false;
        if (ext.equals("pdf")) {
            return d[0] == '%' && d[1] == 'P' && d[2] == 'D' && d[3] == 'F' && d[4] == '-';
        }
        return d[0] == 'P' && d[1] == 'K' && d[2] == 3 && d[3] == 4;
    }
}
