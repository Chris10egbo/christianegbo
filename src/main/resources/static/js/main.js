// 1. Update Copyright Year
const yearEl = document.getElementById("year");
if (yearEl) {
  yearEl.textContent = String(new Date().getFullYear());
}
// 2. Live Digital Clock
function displayTime() {
  const clock = document.querySelector("#clock");
  if (clock) {
    const now = new Date();
    clock.textContent = now.toLocaleTimeString();
  }
}
displayTime();
setInterval(displayTime, 1000);


// 3. Password Visibility Eye Toggle (Login & Register Pages)
const toggleButtons = document.querySelectorAll(".toggle-btn");

toggleButtons.forEach((button) => {
  button.addEventListener("click", () => {
    // Find the closest wrapper and select the input inside it
    const wrapper = button.closest(".password-wrapper");
    // @ts-ignore
    const passwordInput = wrapper.querySelector("input");
    const eyeOpen = button.querySelector(".eye-open");
    const eyeOff = button.querySelector(".eye-off");

    // Toggle input type
    // @ts-ignore
    const isPassword = passwordInput.type === "password";
    // @ts-ignore
    passwordInput.type = isPassword ? "text" : "password";

    // Swap icons and update aria-label
    // @ts-ignore
    eyeOpen.style.display = isPassword ? "none" : "block";
    // @ts-ignore
    eyeOff.style.display = isPassword ? "block" : "none";
    button.setAttribute(
      "aria-label",
      isPassword ? "Hide password" : "Show password",
    );
  });
});

if (
  localStorage.getItem("app-theme") === "dark" ||
  (!localStorage.getItem("app-theme") &&
    window.matchMedia("(prefers-color-scheme: dark)").matches)
) {
  document.documentElement.setAttribute("data-theme", "dark");
}

/*
// 3. Password Visibility Eye Toggle (Login & Register Pages)
const toggleButtons = document.querySelectorAll(".toggle-btn");

toggleButtons.forEach((button) => {
    button.addEventListener("click", () => {
        const wrapper = button.closest(".password-wrapper");
        if (!wrapper) return;

        const passwordInput = wrapper.querySelector("input");
        const eyeOpen = button.querySelector(".eye-open");
        const eyeOff = button.querySelector(".eye-off");

        if (passwordInput && eyeOpen && eyeOff) {
            const isPassword = passwordInput.type === "password";
            passwordInput.type = isPassword ? "text" : "password";

            eyeOpen.style.display = isPassword ? "none" : "block";
            eyeOff.style.display = isPassword ? "block" : "none";
            button.setAttribute(
                "aria-label",
                isPassword ? "Hide password" : "Show password"
            );
        }
    });
});
*/

// 4. Dark Mode Theme Toggle (Synced with "app-theme")
const themeToggleBtn = document.getElementById("theme-toggle");
const htmlElement = document.documentElement;

if (
    localStorage.getItem("app-theme") === "dark" ||
    (!localStorage.getItem("app-theme") && window.matchMedia("(prefers-color-scheme: dark)").matches)
) {
    htmlElement.setAttribute("data-theme", "dark");
}

if (themeToggleBtn) {
    themeToggleBtn.addEventListener("click", () => {
        const isDark = htmlElement.getAttribute("data-theme") === "dark";

        if (isDark) {
            htmlElement.removeAttribute("data-theme");
            localStorage.setItem("app-theme", "light");
        } else {
            htmlElement.setAttribute("data-theme", "dark");
            localStorage.setItem("app-theme", "dark");
        }
    });
}


// 5. Auto-Close Mobile Hamburger Menu When a Link is Clicked
const navToggle = document.getElementById("nav-toggle");
const navLinks = document.querySelectorAll(".nav-menu a");

if (navToggle instanceof HTMLInputElement) {
    navLinks.forEach((link) => {
        link.addEventListener("click", () => {
            navToggle.checked = false;
        });
    });
}