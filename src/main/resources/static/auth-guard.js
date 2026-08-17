const currentUser = JSON.parse(localStorage.getItem('devconnect_user') || 'null');

function sendPresence(userId, online) {
  const body = JSON.stringify({ userId: userId, online: online, at: Date.now() });
  if (online) {
    fetch('/api/auth/presence', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: body
    });
  } else {
    navigator.sendBeacon('/api/auth/presence',
      new Blob([body], { type: 'application/json' }));
  }
}

if (!currentUser) {
  window.location.replace('login.html?reason=required');
} else {
  sendPresence(currentUser.userId, true);
}

window.addEventListener('pagehide', () => {
  const user = JSON.parse(localStorage.getItem('devconnect_user') || 'null');
  if (user) sendPresence(user.userId, false);
});

document.addEventListener('visibilitychange', () => {
  const user = JSON.parse(localStorage.getItem('devconnect_user') || 'null');
  if (!user) return;
  if (document.visibilityState === 'hidden') {
    sendPresence(user.userId, false);
  } else {
    sendPresence(user.userId, true);
  }
});

async function logout() {
  const user = JSON.parse(localStorage.getItem('devconnect_user') || 'null');

  if (user) {
    try {
      await fetch('/api/auth/logout', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ userId: user.userId })
      });
    } catch (err) {
      // Even if this fails (e.g. server down), still log out locally
    }
  }

  localStorage.removeItem('devconnect_user');
  localStorage.removeItem('devconnect_chat');
  window.location.replace('login.html');
}
// ---- Auto-logout after 5 minutes of inactivity ----
const INACTIVITY_LIMIT_MS = 5 * 60 * 1000; // 5 minutes
let inactivityTimer;

function resetInactivityTimer() {
  clearTimeout(inactivityTimer);
  inactivityTimer = setTimeout(() => {
    logout();
  }, INACTIVITY_LIMIT_MS);
}

['mousemove', 'keydown', 'click', 'scroll', 'touchstart'].forEach(eventName => {
  window.addEventListener(eventName, resetInactivityTimer);
});

resetInactivityTimer(); // start the timer as soon as the page loads

// ---- Heartbeat: tells the server "this tab is still open" every 30s ----
setInterval(() => {
  const user = JSON.parse(localStorage.getItem('devconnect_user') || 'null');
  if (user) {
    fetch('/api/auth/heartbeat', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId: user.userId, at: Date.now() })
    }).catch(() => {}); // ignore failures silently
  }
}, 30000); // every 30 seconds