package com.healthflow.request.infrastructure.security;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.nimbusds.jose.util.ResourceRetriever;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.net.MalformedURLException;
import java.net.URL;

@Configuration
public class JwtDecoderConfig {

  private static final Logger log = LoggerFactory.getLogger(JwtDecoderConfig.class);

  @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
  private String jwkSetUri;

  @Bean
  @Primary
  public JwtDecoder jwtDecoder() throws MalformedURLException {
    log.info(">>> Creating custom JwtDecoder with JWK URI: {} <<<", jwkSetUri);
    URL jwkSetUrl = new URL(jwkSetUri);

    ResourceRetriever retriever = new DefaultResourceRetriever(5000, 5000);
    JWKSource<SecurityContext> jwkSource = new RemoteJWKSet<>(jwkSetUrl, retriever);

    DefaultJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
    jwtProcessor.setJWSKeySelector(new com.nimbusds.jose.proc.JWSVerificationKeySelector<>(
        com.nimbusds.jose.JWSAlgorithm.RS256, jwkSource
    ));

    log.info(">>> Custom JwtDecoder created successfully <<<");
    return new NimbusJwtDecoder(jwtProcessor);
  }
}
