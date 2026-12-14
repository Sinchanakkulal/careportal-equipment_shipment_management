
# Stage 1: Build the Play application
FROM sbtscala/scala-sbt:eclipse-temurin-17_1.x AS build

WORKDIR /app

COPY . .

# Uses sbt version from project/build.properties
RUN sbt -batch clean test stage


# Stage 2: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /opt/app

COPY --from=build /app/target/universal/stage/ ./

EXPOSE 10000

CMD ["sh", "-c", "APP=$(find /opt/app/bin -maxdepth 1 -type f ! -name '*.bat' | head -n 1); exec \"$APP\" -Dhttp.address=0.0.0.0 -Dhttp.port=${PORT:-10000} -Dpidfile.path=/tmp/play.pid"]
