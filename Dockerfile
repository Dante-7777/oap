FROM openjdk:8-jre
VOLUME /tmp
VOLUME /logs
ADD target/*.jar app.jar
ENV TZ=Asia/Shanghai
ENV namespace hcop-dev
ENV nacos_addr 192.168.10.193:8848
ENV active dev
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
ENTRYPOINT ["java","-XX:+HeapDumpOnOutOfMemoryError","-XX:HeapDumpPath=/logs","-Dnacos.addr=${nacos_addr}","-Djava.security.egd=file:/dev/./urandom","-Dlog-path=/logs","-Dspring.profiles.active=${active}","-Dhcop.namespace=${namespace}","-jar","/app.jar"]