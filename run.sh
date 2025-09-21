#!/bin/bash

# Navigate to backend and start Spring Boot
cd ./backend
./mvnw spring-boot:run &
BACKEND_PID=$!

# Navigate to frontend and start Vite/React/Next dev server
cd ../frontend
npm install
npm run dev &
FRONTEND_PID=$!

# Wait for both processes to finish
wait $BACKEND_PID $FRONTEND_PID
