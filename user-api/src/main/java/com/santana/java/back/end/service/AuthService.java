package com.santana.java.back.end.service;

import java.time.Instant;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.santana.java.back.end.dto.LoginDTO;
import com.santana.java.back.end.dto.TokenDTO;
import com.santana.java.back.end.model.User;
import com.santana.java.back.end.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String SECRET =
        "minha-chave-secreta-com-pelo-menos-256-bits-ok";

    public TokenDTO login(LoginDTO loginDTO) {
        User user = userRepository.findByCpf(loginDTO.getCpf());
        if (user == null || !passwordEncoder.matches(
                loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("Credenciais inválidas");
        }
        String token = generateToken(user);
        return new TokenDTO(token);
    }

    private String generateToken(User user) {
        try {
            Instant now = Instant.now();
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(user.getCpf())
                .claim("role", "ROLE_" + user.getRole())
                .claim("nome", user.getNome())
                .issueTime(java.util.Date.from(now))
                .expirationTime(java.util.Date.from(
                    now.plusSeconds(3600)))
                .build();

            SecretKey key = new SecretKeySpec(
                SECRET.getBytes(), "HmacSHA256");
            JWSSigner signer = new MACSigner(key);

            SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256), claims);
            signedJWT.sign(signer);

            return signedJWT.serialize();
        } catch (Exception e) {
            throw new RuntimeException(
                "Erro ao gerar token", e);
        }
    }

}
