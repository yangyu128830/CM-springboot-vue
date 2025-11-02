//package com.test.bigevent;
//
//import com.test.bigevent.mapper.ActivityMapper;
//import com.test.bigevent.mapper.ActivityParticipantMapper;
//import com.test.bigevent.mapper.UserMapper;
//import com.test.bigevent.pojo.dto.ActivityDTO;
//import com.test.bigevent.pojo.dto.ActivityParticipantDTO;
//import com.test.bigevent.pojo.dto.ActivityQueryDTO;
//import com.test.bigevent.pojo.entity.ActivityParticipant;
//import com.test.bigevent.pojo.entity.CommunityActivity;
//import com.test.bigevent.pojo.entity.User;
//import com.test.bigevent.service.ActivityParticipantService;
//import com.test.bigevent.service.ActivityService;
//import com.test.bigevent.service.UserService;
//import com.test.bigevent.utils.Md5Util;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//
//import java.sql.Timestamp;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.Date;
//import java.util.List;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@SpringBootTest
//class BigEventApplicationTests {
//
//    @MockBean
//    private ActivityMapper activityMapper;
//
//    @MockBean
//    private ActivityParticipantMapper activityParticipantMapper;
//
//    @MockBean
//    private UserMapper userMapper;
//
//    @Autowired
//    private ActivityService activityService;
//
//    @Autowired
//    private ActivityParticipantService activityParticipantService;
//
//    @Autowired
//    private UserService userService;
//
//    @BeforeEach
//    void setUp() {
//        // 在 Spring Boot 测试环境中，不需要手动初始化 Mockito
//        // MockitoAnnotations.openMocks(this); // 这行可以移除
//    }
//
//    @Test
//    void contextLoads() {
//        // 检查 Spring 上下文是否成功加载
//        assertNotNull(activityService);
//        assertNotNull(userService);
//        assertNotNull(activityParticipantService);
//    }
//
//    // ============= ActivityService 测试方法 =============
//
//    @Test
//    void testCreateActivity() {
//        ActivityDTO activityDTO = createActivityDTO();
//        activityService.createActivity(activityDTO);
//        verify(activityMapper, times(1)).createActivity(activityDTO);
//    }
//
//    @Test
//    void testUpdateActivity() {
//        Integer id = 1;
//        ActivityDTO activityDTO = createActivityDTO();
//        activityService.updateActivity(id, activityDTO);
//        verify(activityMapper, times(1)).updateActivity(id, activityDTO);
//    }
//
//    @Test
//    void testDeleteActivity() {
//        Integer id = 1;
//        activityService.deleteActivity(id);
//        verify(activityMapper, times(1)).deleteActivity(id);
//    }
//
//    @Test
//    void testGetActivityById() {
//        Integer id = 1;
//        CommunityActivity expectedActivity = createCommunityActivity(id, "Test Activity");
//        when(activityMapper.getActivityById(id)).thenReturn(expectedActivity);
//
//        CommunityActivity result = activityService.getActivityById(id);
//
//        assertNotNull(result);
//        assertEquals(expectedActivity.getActivityId(), result.getActivityId());
//        assertEquals(expectedActivity.getTitle(), result.getTitle());
//    }
//
//    @Test
//    void testListActivities() {
//        ActivityQueryDTO queryDTO = new ActivityQueryDTO();
//        List<CommunityActivity> expectedActivities = Arrays.asList(
//                createCommunityActivity(1, "Activity 1"),
//                createCommunityActivity(2, "Activity 2")
//        );
//
//        when(activityMapper.listActivities(queryDTO)).thenReturn(expectedActivities);
//
//        List<CommunityActivity> result = activityService.listActivities(queryDTO);
//
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals("Activity 1", result.get(0).getTitle());
//        assertEquals("Activity 2", result.get(1).getTitle());
//    }
//
//    @Test
//    void testListActivitiesEmpty() {
//        ActivityQueryDTO queryDTO = new ActivityQueryDTO();
//        when(activityMapper.listActivities(queryDTO)).thenReturn(Collections.emptyList());
//
//        List<CommunityActivity> result = activityService.listActivities(queryDTO);
//
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//    }
//
//    @Test
//    void testEnrollActivity() {
//        Integer activityId = 1;
//        String userId = "user1";
//        CommunityActivity activity = createCommunityActivity(activityId, "Test Activity");
//
//        when(activityMapper.getActivityById(activityId)).thenReturn(activity);
//        when(activityParticipantMapper.isUserEnrolled(activityId, userId)).thenReturn(false);
//
//        activityService.enrollActivity(activityId, userId);
//
//        verify(activityMapper, times(1)).getActivityById(activityId);
//        verify(activityParticipantMapper, times(1)).isUserEnrolled(activityId, userId);
//        verify(activityParticipantMapper, times(1)).enrollActivity(activityId, userId);
//    }
//
//    @Test
//    void testEnrollActivity_ActivityNotExists() {
//        Integer activityId = 1;
//        String userId = "user1";
//
//        when(activityMapper.getActivityById(activityId)).thenReturn(null);
//
//        assertThrows(IllegalArgumentException.class, () -> {
//            activityService.enrollActivity(activityId, userId);
//        });
//
//        verify(activityMapper, times(1)).getActivityById(activityId);
//        verify(activityParticipantMapper, never()).isUserEnrolled(activityId, userId);
//        verify(activityParticipantMapper, never()).enrollActivity(activityId, userId);
//    }
//
//    @Test
//    void testEnrollActivity_UserAlreadyEnrolled() {
//        Integer activityId = 1;
//        String userId = "user1";
//        CommunityActivity activity = createCommunityActivity(activityId, "Test Activity");
//
//        when(activityMapper.getActivityById(activityId)).thenReturn(activity);
//        when(activityParticipantMapper.isUserEnrolled(activityId, userId)).thenReturn(true);
//
//        assertThrows(IllegalArgumentException.class, () -> {
//            activityService.enrollActivity(activityId, userId);
//        });
//
//        verify(activityMapper, times(1)).getActivityById(activityId);
//        verify(activityParticipantMapper, times(1)).isUserEnrolled(activityId, userId);
//        verify(activityParticipantMapper, never()).enrollActivity(activityId, userId);
//    }
//
//    // ============= UserService 测试方法 =============
//
//    @Test
//    void testFindByUserName() {
//        String username = "testUser";
//        User expectedUser = createUser(username);
//
//        when(userMapper.findByUserName(username)).thenReturn(expectedUser);
//
//        User result = userService.findByUserName(username);
//
//        assertNotNull(result);
//        assertEquals(username, result.getUsername());
//        verify(userMapper, times(1)).findByUserName(username);
//    }
//
//    @Test
//    void testFindByUserName_NotFound() {
//        String username = "nonExistentUser";
//
//        when(userMapper.findByUserName(username)).thenReturn(null);
//
//        User result = userService.findByUserName(username);
//
//        assertNull(result);
//        verify(userMapper, times(1)).findByUserName(username);
//    }
//
//    @Test
//    void testRegister() {
//        String username = "newUser";
//        String password = "password";
//        String phone = "1234567890";
//
//        when(userMapper.findByUserName(username)).thenReturn(null);
//
//        userService.register(username, password, phone);
//
//        verify(userMapper, times(1)).add(argThat(user ->
//                username.equals(user.getUsername()) &&
//                        user.getUserId() != null &&
//                        user.getPassword() != null &&
//                        user.getCreatedAt() != null
//        ));
//    }
//
//    @Test
//    void testRegisterUserExists() {
//        String username = "existingUser";
//        String password = "password";
//        String phone = "1234567890";
//        User existingUser = createUser(username);
//
//        when(userMapper.findByUserName(username)).thenReturn(existingUser);
//
//        assertThrows(RuntimeException.class, () -> {
//            userService.register(username, password, phone);
//        });
//
//        verify(userMapper, times(1)).findByUserName(username);
//        verify(userMapper, never()).add(any(User.class));
//    }
//
//    // ============= ActivityParticipantService 测试方法 =============
//
//    @Test
//    void testActivityParticipantEnrollActivity() {
//        ActivityParticipantDTO dto = createActivityParticipantDTO();
//
//        when(activityParticipantMapper.insert(any(ActivityParticipant.class))).thenReturn(1);
//
//        boolean result = activityParticipantService.enrollActivity(dto);
//
//        assertTrue(result);
//        verify(activityParticipantMapper, times(1)).insert(any(ActivityParticipant.class));
//    }
//
//    @Test
//    void testActivityParticipantEnrollActivity_Failure() {
//        ActivityParticipantDTO dto = createActivityParticipantDTO();
//
//        when(activityParticipantMapper.insert(any(ActivityParticipant.class))).thenReturn(0);
//
//        boolean result = activityParticipantService.enrollActivity(dto);
//
//        assertFalse(result);
//        verify(activityParticipantMapper, times(1)).insert(any(ActivityParticipant.class));
//    }
//
//    @Test
//    void testActivityParticipantCancelEnrollment() {
//        Integer activityId = 1;
//        String userId = "user1";
//
//        when(activityParticipantMapper.deleteByActivityAndUser(activityId, userId)).thenReturn(1);
//
//        boolean result = activityParticipantService.cancelEnrollment(activityId, userId);
//
//        assertTrue(result);
//        verify(activityParticipantMapper, times(1)).deleteByActivityAndUser(activityId, userId);
//    }
//
//    @Test
//    void testActivityParticipantCancelEnrollment_Failure() {
//        Integer activityId = 1;
//        String userId = "user1";
//
//        when(activityParticipantMapper.deleteByActivityAndUser(activityId, userId)).thenReturn(0);
//
//        boolean result = activityParticipantService.cancelEnrollment(activityId, userId);
//
//        assertFalse(result);
//        verify(activityParticipantMapper, times(1)).deleteByActivityAndUser(activityId, userId);
//    }
//
//    @Test
//    void testActivityParticipantConfirmParticipant() {
//        Integer activityId = 1;
//        String userId = "user1";
//        ActivityParticipant participant = new ActivityParticipant();
//        participant.setStatus((byte)0); // 假设0是待确认状态
//
//        when(activityParticipantMapper.selectByActivityAndUser(activityId, userId)).thenReturn(participant);
//        when(activityParticipantMapper.updateById(any())).thenReturn(1);
//
//        boolean result = activityParticipantService.confirmParticipant(activityId, userId);
//
//        assertTrue(result);
//        verify(activityParticipantMapper, times(1)).selectByActivityAndUser(activityId, userId);
//        verify(activityParticipantMapper, times(1)).updateById(argThat(p ->
//                p.getStatus() != null && p.getStatus() == (byte)1 // 确认后状态应为1
//        ));
//    }
//
//    @Test
//    void testActivityParticipantConfirmParticipant_NotFound() {
//        Integer activityId = 1;
//        String userId = "user1";
//
//        when(activityParticipantMapper.selectByActivityAndUser(activityId, userId)).thenReturn(null);
//
//        boolean result = activityParticipantService.confirmParticipant(activityId, userId);
//
//        assertFalse(result);
//        verify(activityParticipantMapper, times(1)).selectByActivityAndUser(activityId, userId);
//        verify(activityParticipantMapper, never()).updateById(any());
//    }
//
//    // ============= 辅助方法 =============
//
//    private ActivityDTO createActivityDTO() {
//        ActivityDTO dto = new ActivityDTO();
//        dto.setTitle("Test Activity");
//        dto.setDescription("Test Description");
//        dto.setActivityTime(new Date());
//        dto.setLocation("Test Location");
//        return dto;
//    }
//
//    private CommunityActivity createCommunityActivity(Integer activityId, String title) {
//        CommunityActivity activity = new CommunityActivity();
//        activity.setActivityId(activityId);
//        activity.setTitle(title);
//        activity.setDescription("Description");
//        activity.setActivityTime(new Timestamp(System.currentTimeMillis()));
//        return activity;
//    }
//
//    private User createUser(String username) {
//        User user = new User();
//        user.setUserId(UUID.randomUUID().toString());
//        user.setUsername(username);
//        user.setPassword(Md5Util.getMD5String("password"));
//        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
//        return user;
//    }
//
//    private ActivityParticipantDTO createActivityParticipantDTO() {
//        ActivityParticipantDTO dto = new ActivityParticipantDTO();
//        dto.setActivityId(1);
//        dto.setUserId("user1");
//        dto.setStatus((byte)0); // 待确认状态
//        return dto;
//    }
//}