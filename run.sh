#!/bin/bash

# Kill processes using ports 3000 and 8080
echo "Clearing ports 3000 and 8080..."
for port in 3000 8080; do
  PID=$(lsof -ti tcp:$port)
  if [ -n "$PID" ]; then
    echo "Killing process $PID on port $port"
    kill -9 $PID
  fi
done

# Navigate to backend and start Spring Boot
cd ./backend || exit 1
./mvnw spring-boot:run &
BACKEND_PID=$!

# Navigate to frontend and start Vite/React/Next dev server
cd ../frontend || exit 1
npm install
npm run dev &
FRONTEND_PID=$!

# Wait for both processes to finish
wait $BACKEND_PID $FRONTEND_PID
