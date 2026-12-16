package com.santana.java.back.end.controller;

import static org.springframework.security.test.web.servlet
    .request.SecurityMockMvcRequestPostProcessors.jwt;

import com.santana.java.back.end.converter.DTOConverter;
import com.santana.java.back.end.dto.UserDTO;
import com.santana.java.back.end.service.AuthService;
import com.santana.java.back.end.service.UserService;
import com.santana.java.back.end.service.UserServiceTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.ArrayList;
import java.util.List;

@WebMvcTest(UserController.class)
public class UserControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthService authService;

    @Test
    public void testListUsersAuthenticated() throws Exception {
        List<UserDTO> users = new ArrayList<>();
        users.add(DTOConverter
            .convert(UserServiceTest.getUser(1, "Nome 1", "123")));

        Mockito.when(userService.getAll()).thenReturn(users);

        mockMvc.perform(MockMvcRequestBuilders.get("/user")
                .with(jwt()))
            .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testListUsersUnauthenticated() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/user"))
            .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    public void testDeleteUserAsAdmin() throws Exception {
        Mockito.doNothing().when(userService).delete(1L);

        mockMvc.perform(MockMvcRequestBuilders.delete("/user/1")
                .with(jwt().authorities(
                    new SimpleGrantedAuthority("ROLE_ADMIN"))))
            .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testDeleteUserAsUserForbidden() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/user/1")
                .with(jwt().authorities(
                    new SimpleGrantedAuthority("ROLE_USER"))))
            .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

}
