FROM eclipse-temurin:25
RUN useradd --system --create-home appuser
EXPOSE 8080
COPY backend/target/digital-product-pass.jar digital-product-pass.jar
USER appuser
ENTRYPOINT ["java", "-jar", "digital-product-pass.jar"]