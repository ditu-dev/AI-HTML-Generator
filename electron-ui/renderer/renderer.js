const state = {
  username: "",
  password: "",
};

const views = {
  login: document.getElementById("login-view"),
  register: document.getElementById("register-view"),
  generator: document.getElementById("generator-view"),
};

const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const generateForm = document.getElementById("generate-form");

const loginMessage = document.getElementById("login-message");
const registerMessage = document.getElementById("register-message");
const generateMessage = document.getElementById("generate-message");
const htmlOutput = document.getElementById("html-output");
const preview = document.getElementById("preview");
const backendStatusText = document.getElementById("backend-status-text");
const statusDot = document.querySelector(".dot");

function showView(name) {
  Object.entries(views).forEach(([key, node]) => {
    node.classList.toggle("is-active", key === name);
  });
}

async function request(endpoint, method, body) {
  return window.backend.request({ endpoint, method, body });
}

async function checkHealth() {
  const response = await request("/api/health", "GET");
  if (response.ok) {
    backendStatusText.textContent = "Backend online at http://localhost:8080";
    statusDot.classList.add("is-online");
    return;
  }

  backendStatusText.textContent = "Backend offline. Start Spring Boot on localhost:8080.";
}

document.getElementById("show-register").addEventListener("click", () => {
  loginMessage.textContent = "";
  showView("register");
});

document.getElementById("show-login").addEventListener("click", () => {
  registerMessage.textContent = "";
  showView("login");
});

document.getElementById("logout-button").addEventListener("click", () => {
  state.username = "";
  state.password = "";
  htmlOutput.value = "";
  preview.srcdoc = "";
  generateMessage.textContent = "Signed out.";
  showView("login");
});

loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  loginMessage.textContent = "Signing in...";

  const username = document.getElementById("login-username").value.trim();
  const password = document.getElementById("login-password").value;

  const response = await request("/api/auth/login", "POST", { username, password });
  loginMessage.textContent = response.data.message || "Unknown response.";

  if (!response.ok) {
    return;
  }

  state.username = username;
  state.password = password;
  generateMessage.textContent = "Signed in. Ready to generate.";
  showView("generator");
});

registerForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  registerMessage.textContent = "Creating account...";

  const username = document.getElementById("register-username").value.trim();
  const password = document.getElementById("register-password").value;

  const response = await request("/api/auth/register", "POST", { username, password });
  registerMessage.textContent = response.data.message || "Unknown response.";

  if (response.ok) {
    document.getElementById("register-username").value = "";
    document.getElementById("register-password").value = "";
  }
});

generateForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  generateMessage.textContent = "Generating HTML...";

  const prompt = document.getElementById("prompt").value.trim();
  const response = await request("/api/generate", "POST", {
    username: state.username,
    password: state.password,
    prompt,
  });

  if (!response.ok) {
    generateMessage.textContent = response.data.message || "Request failed.";
    return;
  }

  const html = response.data.html || "";
  generateMessage.textContent = response.data.mode === "html"
    ? "HTML generated successfully."
    : "Backend returned a message instead of HTML.";
  htmlOutput.value = html;
  preview.srcdoc = html;
});

checkHealth();
