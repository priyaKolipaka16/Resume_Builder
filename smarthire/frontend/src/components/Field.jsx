import { useId } from 'react';

export default function Field({ label, hint, error, as = 'input', ...props }) {
  const id = useId();
  const Tag = as;
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <Tag id={id} aria-invalid={error ? 'true' : undefined} aria-describedby={hint || error ? `${id}-d` : undefined} {...props} />
      {(hint || error) && (
        <p id={`${id}-d`} className={error ? 'field-error' : 'field-hint'}>
          {error || hint}
        </p>
      )}
    </div>
  );
}
