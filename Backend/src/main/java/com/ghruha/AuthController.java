package com.ghruha;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AuthController {

    record User(@NotNull String username, @NotNull String email, @NotNull String password) {}

    record LoginUser(@NotNull String email, @NotNull String password) {}

    private final MongoTemplate mongo;
    private final JwtService jwt;
    // Also verifies the $2b$ hashes already stored by the Python app
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    AuthController(MongoTemplate mongo, JwtService jwt) {
        this.mongo = mongo;
        this.jwt = jwt;
    }

    @PostMapping("/signup")
    Map<String, String> signup(@Valid @RequestBody User user) {
        if (findUser(user.email()) != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already exists");
        }
        if (user.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        mongo.insert(new Document("email", user.email())
                .append("password", encoder.encode(user.password())), "users");
        return Map.of("message", "User created successfully");
    }

    @PostMapping("/login")
    Map<String, String> login(@Valid @RequestBody LoginUser user) {
        Document stored = findUser(user.email());
        if (stored == null || !(stored.get("password") instanceof String hash)
                || !encoder.matches(user.password(), hash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return Map.of("access_token", jwt.createToken(user.email()), "token_type", "bearer");
    }

    private Document findUser(String email) {
        return mongo.findOne(Query.query(Criteria.where("email").is(email)), Document.class, "users");
    }
}
