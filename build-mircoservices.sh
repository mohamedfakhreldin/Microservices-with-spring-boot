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
mvn clean package -DskipTests

# EUREKA SERVER BUILD
cd ..
cd eurekaserver
mvn clean package -DskipTests
#GATEWAY SERVER BUILD
cd ..
cd gatewayserver
mvn clean package -DskipTests
#MESSAGEBROKER BUILD
cd ..
cd messegebroker
mvn clean package -DskipTests