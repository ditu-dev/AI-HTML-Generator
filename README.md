AI HTML Generator
This is a Spring Boot backend for a small project that lets a user create an account, log in, and generate HTML from a prompt.
At the beginning, this project was a JavaFX desktop app. After that, it was changed into a Spring Boot backend so it could work with a separate frontend through HTTP requests.
I also first added the Electron UI inside this project by mistake. Later, I removed it from here and moved the frontend work to a separate VS Code project instead. So this repository is meant to stay as the backend.

What it does
- register a user
- log in a user
- store accounts locally
- call the Gemini API to generate HTML
- return JSON responses to a frontend
- use a simple local fallback generator if the AI call fails

Main endpoints
- GET /api/health`
- POST /api/auth/register`
- POST /api/auth/login`
- POST /api/generate`

The backend usually runs on:
`http://localhost:8080`

Example request

For generation:

json
{
  "username": "diturobert",
  "password": "passworD123!",
  "prompt": "website with textbox"
}


Tech used
- Java 17
- Spring Boot
- Maven
- org.json

Notes
- accounts are stored in a local "accounts.properties" file
- passwords are hashed
- this is a learning project not a product
- the frontend is separate from this repo

Running
If Maven is installed:

bash

mvn spring-boot:run


Or run org.example.Main from IntelliJ.

Repository:
[https://github.com/ditu-dev/AI-HTML-Generator](https://github.com/ditu-dev/AI-HTML-Generator)
