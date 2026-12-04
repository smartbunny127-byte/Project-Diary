(() => {
  const APK_URL =
    "https://github.com/smartbunny127-byte/Project-Diary/releases/download/v1.0.0/app-debug.apk";

  const yearEl = document.getElementById("currentYear");
  if (yearEl) {
    yearEl.textContent = String(new Date().getFullYear());
  }

  const copyBtn = document.getElementById("copyLinkBtn");
  const feedbackEl = document.getElementById("copyFeedback");

  if (copyBtn && feedbackEl) {
    copyBtn.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(APK_URL);
        feedbackEl.textContent = "Direct APK download link copied to clipboard.";
      } catch {
        feedbackEl.textContent = APK_URL;
      }
    });
  }
})();
