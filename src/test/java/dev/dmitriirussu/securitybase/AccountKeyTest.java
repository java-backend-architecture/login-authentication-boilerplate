package dev.dmitriirussu.securitybase;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.hamcrest.Matchers.not;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional   // MockMvc runs in the test thread: every change is rolled back after each test
class AccountKeyTest {

    // Seed data (data.sql): account A has two logins, account B has one.
    private static final String ACCOUNT_A = "11111111-1111-1111-1111-111111111111";
    private static final String ACCOUNT_B = "22222222-2222-2222-2222-222222222222";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Test
    void registration_creates_account_keyed_by_uuid_in_standard_tables() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("email", "new@x.com")
                        .param("password", "password1")
                        .param("confirmPassword", "password1"))
                .andExpect(redirectedUrl("/login"));

        String userId = jdbc.sql("select user_id from logins where login = 'new@x.com'")
                .query(String.class)
                .single();

        // The key is a UUID, not the login; the login is stored only in logins.
        assertThat(UUID.fromString(userId).toString()).isEqualTo(userId);
        assertThat(count("select count(*) from users where username = :v", userId)).isEqualTo(1);
        assertThat(count("select count(*) from users where username = :v", "new@x.com")).isZero();
        assertThat(count(
                "select count(*) from authorities where username = :v and authority = 'ROLE_USER'",
                userId)).isEqualTo(1);
    }

    @Test
    void every_login_of_an_account_signs_in_as_the_same_account() throws Exception {
        signIn("a@gmail.com", "123").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("a.alt@gmail.com", "123").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("b@gmail.com", "456").andExpect(authenticated().withUsername(ACCOUNT_B));
    }

    @Test
    void login_lifecycle_never_changes_the_account_key() throws Exception {
        MockHttpSession session = sessionOf("a@gmail.com", "123");

        mvc.perform(post("/logins/add").session(session).with(csrf())
                        .param("login", "a.new@gmail.com"))
                .andExpect(redirectedUrl("/"));
        signIn("a.new@gmail.com", "123").andExpect(authenticated().withUsername(ACCOUNT_A));

        mvc.perform(post("/logins/delete").session(session).with(csrf())
                        .param("login", "a@gmail.com"))
                .andExpect(redirectedUrl("/"));
        signIn("a@gmail.com", "123").andExpect(unauthenticated());
        signIn("a.new@gmail.com", "123").andExpect(authenticated().withUsername(ACCOUNT_A));
    }

    @Test
    void the_last_login_cannot_be_removed() throws Exception {
        MockHttpSession session = sessionOf("b@gmail.com", "456");

        mvc.perform(post("/logins/delete").session(session).with(csrf())
                        .param("login", "b@gmail.com"))
                .andExpect(redirectedUrl("/"));

        signIn("b@gmail.com", "456").andExpect(authenticated().withUsername(ACCOUNT_B));
    }

    @Test
    void password_belongs_to_the_account_not_to_a_login() throws Exception {
        MockHttpSession session = sessionOf("a@gmail.com", "123");

        mvc.perform(post("/password").session(session).with(csrf())
                        .param("oldPassword", "123")
                        .param("newPassword", "new-password-1")
                        .param("confirmPassword", "new-password-1"))
                .andExpect(redirectedUrl("/"));

        // The standard manager stored the hash in the standard users table under the UUID.
        String stored = jdbc.sql("select password from users where username = :id")
                .param("id", ACCOUNT_A)
                .query(String.class)
                .single();
        assertThat(stored).startsWith("{bcrypt}");

        signIn("a.alt@gmail.com", "new-password-1").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("a@gmail.com", "123").andExpect(unauthenticated());
    }

    @Test
    void sign_in_page_matches_the_contract_form_login_expects() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/login\"")))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("href=\"/register\"")));
    }

    @Test
    void profile_page_shows_the_account_key_and_all_its_logins() throws Exception {
        mvc.perform(get("/").session(sessionOf("a.alt@gmail.com", "123")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ACCOUNT_A)))
                .andExpect(content().string(containsString("a@gmail.com")))
                .andExpect(content().string(containsString("a.alt@gmail.com")))
                // Several logins: removal is offered.
                .andExpect(content().string(containsString("/logins/delete")));

        // A single login: the page must not offer to remove it.
        mvc.perform(get("/").session(sessionOf("b@gmail.com", "456")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/logins/delete"))));
    }

    private ResultActions signIn(String login, String password) throws Exception {
        return mvc.perform(formLogin().user(login).password(password));
    }

    private MockHttpSession sessionOf(String login, String password) throws Exception {
        MvcResult result = signIn(login, password).andExpect(authenticated()).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private int count(String sql, String value) {
        return jdbc.sql(sql).param("v", value).query(Integer.class).single();
    }
}
