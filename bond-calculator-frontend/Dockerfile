FROM node:18-alpine

# Set working directory
WORKDIR /usr/src/app

# Create package.json for a simple HTTP server
RUN echo '{\
  "name": "bond-calculator-frontend",\
  "version": "1.0.0",\
  "description": "Bond Calculator Frontend",\
  "main": "server.js",\
  "scripts": {\
    "start": "node server.js"\
  },\
  "dependencies": {\
    "express": "^4.18.2",\
    "cors": "^2.8.5"\
  }\
}' > package.json

# Install dependencies
RUN npm install

# Create a simple Express server
RUN echo 'const express = require("express");\
const cors = require("cors");\
const path = require("path");\
\
const app = express();\
const PORT = process.env.PORT || 3000;\
\
app.use(cors());\
app.use(express.static("."));\
\
app.get("/", (req, res) => {\
  res.sendFile(path.join(__dirname, "index.html"));\
});\
\
app.listen(PORT, "0.0.0.0", () => {\
  console.log(`Bond Calculator Frontend running on port ${PORT}`);\
});' > server.js

# Copy the HTML file
COPY index.html .

# Expose port
EXPOSE 3000

# Start the server
CMD ["npm", "start"]