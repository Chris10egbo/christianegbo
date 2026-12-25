const yearEl = document.getElementById("year");
if (yearEl) yearEl.textContent = String(new Date().getFullYear());

function displayTime() {
    let clock = document.querySelector("#clock");
    let now = new Date();
    if (clock) clock.textContent = now.toLocaleTimeString();

}
displayTime()
setInterval(displayTime, 1000);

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



if (localStorage.getItem("app-theme") === "dark" || (!localStorage.getItem("app-theme") && window.matchMedia("(prefers-color-scheme: dark)").matches)) {
        document.documentElement.setAttribute("data-theme", "dark");
    }