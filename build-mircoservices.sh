# ACCOUNTS BUILD
cd accounts
mvn clean package  -DskipTests

# CARDS BUILD
cd ..
cd cards
mvn clean package -DskipTests

# CONFIGSERVER BUILD
cd ..
cd configserver
mvn clean package -DskipTests

# LOANS BUILD
cd ..
cd loans
mvn spring-boot:build-image

# EUREKA SERVER BUILD
cd ..
cd eureka-server
mvn clean package
