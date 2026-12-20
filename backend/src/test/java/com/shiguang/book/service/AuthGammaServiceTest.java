package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.LoginDTO;
import com.shiguang.book.dto.ProfileUpdateDTO;
import com.shiguang.book.entity.LoginAttempt;
import com.shiguang.book.entity.User;
import com.shiguang.book.mapper.LoginAttemptMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.util.JwtUtil;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthGammaServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private LoginAttemptMapper attemptMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @BeforeAll
    static void initMybatisCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, User.class);
        TableInfoHelper.initTableInfo(assistant, LoginAttempt.class);
    }

    @Test
    void testUpdateProfileTrimsFieldsAndMasksPassword() {
        User existing = new User();
        existing.setId(5L);
        existing.setPassword("bcrypt-secret");
        when(userMapper.selectById(5L)).thenReturn(existing);

        ProfileUpdateDTO dto = new ProfileUpdateDTO();
        dto.setNickname("  新昵称  ");
        dto.setDept("  软件学院  ");

        User updated = authService.updateProfile(5L, dto);
        assertEquals("新昵称", updated.getNickname());
        assertEquals("软件学院", updated.getDept());
        assertNull(updated.getPassword());
        verify(userMapper).updateById(existing);
    }

    @Test
    void testUpdateProfileBlankDeptDefaultsToPlaceholder() {
        User existing = new User();
        existing.setId(6L);
        when(userMapper.selectById(6L)).thenReturn(existing);

        ProfileUpdateDTO dto = new ProfileUpdateDTO();
        dto.setNickname("同学A");
        dto.setDept("   ");

        User updated = authService.updateProfile(6L, dto);
        assertEquals("未填写", updated.getDept());
    }

    @Test
    void testUpdateProfileMissingUserThrows404() {
        when(userMapper.selectById(999L)).thenReturn(null);
        ProfileUpdateDTO dto = new ProfileUpdateDTO();
        dto.setNickname("不存在");
        assertEquals(404, assertThrows(BizException.class,
                () -> authService.updateProfile(999L, dto)).getCode());
    }

    @Test
    void testCheckLockCountsOnlyFailuresAfterLatestSuccess() {
        LoginAttempt lastSuccess = new LoginAttempt();
        lastSuccess.setSuccess(1);
        lastSuccess.setCreatedAt(LocalDateTime.now().minusMinutes(2));

        User dbUser = new User();
        dbUser.setId(1L);
        dbUser.setPhone("13800000001");
        dbUser.setPassword(new BCryptPasswordEncoder().encode("123456"));
        dbUser.setStatus(1);

        when(attemptMapper.selectOne(any())).thenReturn(lastSuccess);
        when(attemptMapper.selectCount(any())).thenReturn(1L);
        when(userMapper.selectOne(any())).thenReturn(dbUser);
        when(jwtUtil.create(1L)).thenReturn("jwt-after-reset");

        LoginDTO dto = new LoginDTO();
        dto.setPhone("13800000001");
        dto.setPassword("123456");

        Map<String, Object> res = authService.login(dto);
        assertEquals("jwt-after-reset", res.get("token"));
        verify(attemptMapper).selectOne(any());
        verify(attemptMapper).selectCount(any());
    }
}
