export const AUTH_PAGE_STYLES = `
  .auth-page { display: flex; min-height: 100vh; align-items: center; justify-content: center; background: #161826; }
  .card { display: flex; flex-direction: column; gap: 0.75rem; width: min(380px, 90vw); padding: 2rem; border-radius: 12px; background: #1e2130; color: #cdd6f4; }
  h1 { margin: 0; color: #9184d9; font-size: 1.4rem; }
  h2 { margin: 0 0 0.5rem; font-weight: 500; font-size: 1rem; }
  .hint { margin: 0; font-size: 0.85rem; opacity: 0.8; }
  label { display: flex; flex-direction: column; gap: 0.25rem; font-size: 0.9rem; }
  input, select { padding: 0.5rem; border-radius: 6px; border: 1px solid #3b3f55; background: #161826; color: inherit; }
  button { margin-top: 0.5rem; padding: 0.6rem; border: 0; border-radius: 6px; background: #9184d9; color: #161826; font-weight: 600; cursor: pointer; }
  button:disabled { opacity: 0.6; cursor: default; }
  .error { margin: 0; color: #f38ba8; font-size: 0.85rem; }
`;
