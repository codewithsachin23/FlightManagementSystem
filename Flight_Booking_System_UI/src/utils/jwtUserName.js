export function getEmailFromToken(token) {
  if (!token || token === 'null') return null;
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return payload.sub || null;
  } catch (err) {
    console.error('Failed to decode token:', err);
    return null;
  }
}
