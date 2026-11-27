// Keeps the last recommendation response so the job details page can show a job without another request.
let last = null;
export const jobsCache = {
  set(value) { last = value; },
  get() { return last; },
  clear() { last = null; },
};
