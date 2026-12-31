# [[title]]

A web application in Java 25, made with [Summer](https://summer.williamsolari.com).

## Before the first start

You need JDK 25 and Maven 3.9 or later.
~if compose
~if dbserver

Start the database. This needs Docker; with a database of your own, change `db.url` and `db.user` in
`src/main/resources/application.properties` and the password in `config/application.properties`.
~end
~if redis

Redis has to run, for the tests too. `compose.yaml` has one for Docker; with one of your own (8.4 or newer), change `redis.url` in
`src/main/resources/application.properties`.
~end

```sh
docker compose up -d
```
~end

## Run it

```sh
mvn summer:dev
```

It starts the application, and again when you save a file.

~if examples
~if pages
- <http://localhost:[[port]]/> shows the notes.
~end
- <http://localhost:[[port]]/api/notes> has them as JSON.
~else
- <http://localhost:[[port]]/hello/Ada> says hello.
~end
~if openapi
- <http://localhost:[[port]]/docs> describes the API.
~end
~if login

## Log in

The first account is `admin`. On your computer its password is in `config/application.properties`. Where `app.first-password` is not set, a
password is made up at the first start and written to the log.
~if !pages

A program gets a token first, and sends it with each request:

```sh
curl -d login=admin -d password=summer-on-my-computer http://localhost:[[port]]/token
~if examples
curl -H "Authorization: Bearer THE_ACCESS_TOKEN" http://localhost:[[port]]/api/notes
~end
```
~end
~end

## Test and build it

```sh
mvn package
java -jar target/[[artifact]].jar
```

`target/[[artifact]].jar` is the whole application in one file.
~if docker

```sh
docker build -t [[artifact]] .
docker run -p [[port]]:[[port]] [[artifact]]
```
~end

## On a server

An environment variable wins over the files: `SERVER_PORT=9000` is `server.port=9000`. The file `config/application.properties` is not in the
jar.
~if dbserver
Set `DB_URL`, `DB_USER` and `DB_PASSWORD` there.
~end
~if redis
Set `REDIS_URL` there, and `REDIS_PASSWORD` if it has one.
~end
~if login
~if !pages
Set `SECURITY_JWT_SECRET` to a long random text: without it, all tokens end when the application stops.
~end
~end
~if mail
For mails, set `MAIL_HOST`, `MAIL_USER`, `MAIL_PASSWORD` and `MAIL_FROM`.
~end
