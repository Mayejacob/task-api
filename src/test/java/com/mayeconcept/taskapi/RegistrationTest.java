package com.mayeconcept.taskapi;

import com.mayeconcept.taskapi.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RegistrationTest {
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired WebApplicationContext context;
    MockMvc mvc;

    @BeforeEach
    void setup() { mvc = webAppContextSetup(context).build(); }

    @Test
    void registration() throws Exception {
        String json = """
                {"name":"Ada","email":"Ada@example.test","password":"Local-demo-only-123","role":"ADMIN"}
                """;
        mvc.perform(post("/api/auth/register").contentType("application/json").content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.data.password").doesNotExist());

        var user = userRepository.findByEmailIgnoreCase("ada@example.test").orElseThrow();

        assertTrue(encoder.matches("Local-demo-only-123", user.getPassword()));
        mvc.perform(post("/api/auth/register").contentType("application/json")
                        .content(json.replace("Ada@", "ada@")))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsShortPassword() throws Exception {
        mvc.perform(post("/api/auth/register").contentType("application/json").content("""
                {"name":"Ada","email":"ada@example.test","password":"short"}
                """)).andExpect(status().isBadRequest());
    }
}
