cd accounts
mvn clean package  -DskipTests
cd ..
cd cards
mvn clean package -DskipTests
cd ..
cd configserver
mvn clean package -DskipTests
cd ..
cd loans
mvn spring-boot:build-image