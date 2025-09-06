package org.fleetmanagement.user.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.fleetmanagement.user.domain.UserAsserts.*;
import static org.fleetmanagement.user.web.rest.TestUtil.createUpdateProxyForBean;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.fleetmanagement.user.IntegrationTest;
import org.fleetmanagement.user.domain.Role;
import org.fleetmanagement.user.domain.User;
import org.fleetmanagement.user.repository.UserRepository;
import org.fleetmanagement.user.repository.search.UserSearchRepository;
import org.fleetmanagement.user.service.UserService;
import org.fleetmanagement.user.service.dto.UserDTO;
import org.fleetmanagement.user.service.mapper.UserMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link UserResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class UserResourceIT {

    private static final String DEFAULT_FIRST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FIRST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LAST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_LAST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_PROFILE_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_PROFILE_IMAGE_URL = "BBBBBBBBBB";

    private static final String DEFAULT_MAIL = "AAAAAAAAAA";
    private static final String UPDATED_MAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_PHONE_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_PASSWORD = "AAAAAAAAAA";
    private static final String UPDATED_PASSWORD = "BBBBBBBBBB";

    private static final String DEFAULT_OLD_PASSWORD = "AAAAAAAAAA";
    private static final String UPDATED_OLD_PASSWORD = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_LAST_LOGIN_AT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_LAST_LOGIN_AT = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_LAST_LOGIN_AT = LocalDate.ofEpochDay(-1L);

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final Boolean DEFAULT_IS_VERIFIED = false;
    private static final Boolean UPDATED_IS_VERIFIED = true;

    private static final String DEFAULT_VERIFICATION_TOKEN = "AAAAAAAAAA";
    private static final String UPDATED_VERIFICATION_TOKEN = "BBBBBBBBBB";

    private static final String DEFAULT_RESET_TOKEN = "AAAAAAAAAA";
    private static final String UPDATED_RESET_TOKEN = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_RESET_TOKEN_EXPIRY = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_RESET_TOKEN_EXPIRY = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_RESET_TOKEN_EXPIRY = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_TWO_FACTOR_CODE = "AAAAAAAAAA";
    private static final String UPDATED_TWO_FACTOR_CODE = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_TWO_FACTOR_EXPIRY = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_TWO_FACTOR_EXPIRY = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_TWO_FACTOR_EXPIRY = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_CREATED_AT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_CREATED_AT = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_CREATED_AT = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_UPDATED_AT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_UPDATED_AT = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_UPDATED_AT = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_DELETED_AT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DELETED_AT = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DELETED_AT = LocalDate.ofEpochDay(-1L);

    private static final String ENTITY_API_URL = "/api/users";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/users/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private UserRepository userRepositoryMock;

    @Autowired
    private UserMapper userMapper;

    @Mock
    private UserService userServiceMock;

    @Autowired
    private UserSearchRepository userSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restUserMockMvc;

    private User user;

    private User insertedUser;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static User createEntity() {
        return new User()
            .firstName(DEFAULT_FIRST_NAME)
            .lastName(DEFAULT_LAST_NAME)
            .profileImageUrl(DEFAULT_PROFILE_IMAGE_URL)
            .mail(DEFAULT_MAIL)
            .phoneNumber(DEFAULT_PHONE_NUMBER)
            .password(DEFAULT_PASSWORD)
            .oldPassword(DEFAULT_OLD_PASSWORD)
            .lastLoginAt(DEFAULT_LAST_LOGIN_AT)
            .isActive(DEFAULT_IS_ACTIVE)
            .isVerified(DEFAULT_IS_VERIFIED)
            .verificationToken(DEFAULT_VERIFICATION_TOKEN)
            .resetToken(DEFAULT_RESET_TOKEN)
            .resetTokenExpiry(DEFAULT_RESET_TOKEN_EXPIRY)
            .twoFactorCode(DEFAULT_TWO_FACTOR_CODE)
            .twoFactorExpiry(DEFAULT_TWO_FACTOR_EXPIRY)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT)
            .deletedAt(DEFAULT_DELETED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static User createUpdatedEntity() {
        return new User()
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .profileImageUrl(UPDATED_PROFILE_IMAGE_URL)
            .mail(UPDATED_MAIL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .password(UPDATED_PASSWORD)
            .oldPassword(UPDATED_OLD_PASSWORD)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .isVerified(UPDATED_IS_VERIFIED)
            .verificationToken(UPDATED_VERIFICATION_TOKEN)
            .resetToken(UPDATED_RESET_TOKEN)
            .resetTokenExpiry(UPDATED_RESET_TOKEN_EXPIRY)
            .twoFactorCode(UPDATED_TWO_FACTOR_CODE)
            .twoFactorExpiry(UPDATED_TWO_FACTOR_EXPIRY)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .deletedAt(UPDATED_DELETED_AT);
    }

    @BeforeEach
    void initTest() {
        user = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedUser != null) {
            userRepository.delete(insertedUser);
            userSearchRepository.delete(insertedUser);
            insertedUser = null;
        }
    }

    @Test
    @Transactional
    void createUser() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        // Create the User
        UserDTO userDTO = userMapper.toDto(user);
        var returnedUserDTO = om.readValue(
            restUserMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserDTO.class
        );

        // Validate the User in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUser = userMapper.toEntity(returnedUserDTO);
        assertUserUpdatableFieldsEquals(returnedUser, getPersistedUser(returnedUser));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedUser = returnedUser;
    }

    @Test
    @Transactional
    void createUserWithExistingId() throws Exception {
        // Create the User with an existing ID
        user.setId(1L);
        UserDTO userDTO = userMapper.toDto(user);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restUserMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFirstNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        // set the field null
        user.setFirstName(null);

        // Create the User, which fails.
        UserDTO userDTO = userMapper.toDto(user);

        restUserMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkLastNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        // set the field null
        user.setLastName(null);

        // Create the User, which fails.
        UserDTO userDTO = userMapper.toDto(user);

        restUserMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPhoneNumberIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        // set the field null
        user.setPhoneNumber(null);

        // Create the User, which fails.
        UserDTO userDTO = userMapper.toDto(user);

        restUserMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPasswordIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        // set the field null
        user.setPassword(null);

        // Create the User, which fails.
        UserDTO userDTO = userMapper.toDto(user);

        restUserMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        // set the field null
        user.setIsActive(null);

        // Create the User, which fails.
        UserDTO userDTO = userMapper.toDto(user);

        restUserMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllUsers() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList
        restUserMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(user.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].profileImageUrl").value(hasItem(DEFAULT_PROFILE_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].mail").value(hasItem(DEFAULT_MAIL)))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].password").value(hasItem(DEFAULT_PASSWORD)))
            .andExpect(jsonPath("$.[*].oldPassword").value(hasItem(DEFAULT_OLD_PASSWORD)))
            .andExpect(jsonPath("$.[*].lastLoginAt").value(hasItem(DEFAULT_LAST_LOGIN_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED)))
            .andExpect(jsonPath("$.[*].verificationToken").value(hasItem(DEFAULT_VERIFICATION_TOKEN)))
            .andExpect(jsonPath("$.[*].resetToken").value(hasItem(DEFAULT_RESET_TOKEN)))
            .andExpect(jsonPath("$.[*].resetTokenExpiry").value(hasItem(DEFAULT_RESET_TOKEN_EXPIRY.toString())))
            .andExpect(jsonPath("$.[*].twoFactorCode").value(hasItem(DEFAULT_TWO_FACTOR_CODE)))
            .andExpect(jsonPath("$.[*].twoFactorExpiry").value(hasItem(DEFAULT_TWO_FACTOR_EXPIRY.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())))
            .andExpect(jsonPath("$.[*].deletedAt").value(hasItem(DEFAULT_DELETED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUsersWithEagerRelationshipsIsEnabled() throws Exception {
        when(userServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restUserMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(userServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUsersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(userServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restUserMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(userRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getUser() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get the user
        restUserMockMvc
            .perform(get(ENTITY_API_URL_ID, user.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(user.getId().intValue()))
            .andExpect(jsonPath("$.firstName").value(DEFAULT_FIRST_NAME))
            .andExpect(jsonPath("$.lastName").value(DEFAULT_LAST_NAME))
            .andExpect(jsonPath("$.profileImageUrl").value(DEFAULT_PROFILE_IMAGE_URL))
            .andExpect(jsonPath("$.mail").value(DEFAULT_MAIL))
            .andExpect(jsonPath("$.phoneNumber").value(DEFAULT_PHONE_NUMBER))
            .andExpect(jsonPath("$.password").value(DEFAULT_PASSWORD))
            .andExpect(jsonPath("$.oldPassword").value(DEFAULT_OLD_PASSWORD))
            .andExpect(jsonPath("$.lastLoginAt").value(DEFAULT_LAST_LOGIN_AT.toString()))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE))
            .andExpect(jsonPath("$.isVerified").value(DEFAULT_IS_VERIFIED))
            .andExpect(jsonPath("$.verificationToken").value(DEFAULT_VERIFICATION_TOKEN))
            .andExpect(jsonPath("$.resetToken").value(DEFAULT_RESET_TOKEN))
            .andExpect(jsonPath("$.resetTokenExpiry").value(DEFAULT_RESET_TOKEN_EXPIRY.toString()))
            .andExpect(jsonPath("$.twoFactorCode").value(DEFAULT_TWO_FACTOR_CODE))
            .andExpect(jsonPath("$.twoFactorExpiry").value(DEFAULT_TWO_FACTOR_EXPIRY.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()))
            .andExpect(jsonPath("$.deletedAt").value(DEFAULT_DELETED_AT.toString()));
    }

    @Test
    @Transactional
    void getUsersByIdFiltering() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        Long id = user.getId();

        defaultUserFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultUserFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultUserFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllUsersByFirstNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where firstName equals to
        defaultUserFiltering("firstName.equals=" + DEFAULT_FIRST_NAME, "firstName.equals=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByFirstNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where firstName in
        defaultUserFiltering("firstName.in=" + DEFAULT_FIRST_NAME + "," + UPDATED_FIRST_NAME, "firstName.in=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByFirstNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where firstName is not null
        defaultUserFiltering("firstName.specified=true", "firstName.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByFirstNameContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where firstName contains
        defaultUserFiltering("firstName.contains=" + DEFAULT_FIRST_NAME, "firstName.contains=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByFirstNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where firstName does not contain
        defaultUserFiltering("firstName.doesNotContain=" + UPDATED_FIRST_NAME, "firstName.doesNotContain=" + DEFAULT_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByLastNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastName equals to
        defaultUserFiltering("lastName.equals=" + DEFAULT_LAST_NAME, "lastName.equals=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByLastNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastName in
        defaultUserFiltering("lastName.in=" + DEFAULT_LAST_NAME + "," + UPDATED_LAST_NAME, "lastName.in=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByLastNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastName is not null
        defaultUserFiltering("lastName.specified=true", "lastName.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByLastNameContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastName contains
        defaultUserFiltering("lastName.contains=" + DEFAULT_LAST_NAME, "lastName.contains=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByLastNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastName does not contain
        defaultUserFiltering("lastName.doesNotContain=" + UPDATED_LAST_NAME, "lastName.doesNotContain=" + DEFAULT_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllUsersByProfileImageUrlIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where profileImageUrl equals to
        defaultUserFiltering("profileImageUrl.equals=" + DEFAULT_PROFILE_IMAGE_URL, "profileImageUrl.equals=" + UPDATED_PROFILE_IMAGE_URL);
    }

    @Test
    @Transactional
    void getAllUsersByProfileImageUrlIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where profileImageUrl in
        defaultUserFiltering(
            "profileImageUrl.in=" + DEFAULT_PROFILE_IMAGE_URL + "," + UPDATED_PROFILE_IMAGE_URL,
            "profileImageUrl.in=" + UPDATED_PROFILE_IMAGE_URL
        );
    }

    @Test
    @Transactional
    void getAllUsersByProfileImageUrlIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where profileImageUrl is not null
        defaultUserFiltering("profileImageUrl.specified=true", "profileImageUrl.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByProfileImageUrlContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where profileImageUrl contains
        defaultUserFiltering(
            "profileImageUrl.contains=" + DEFAULT_PROFILE_IMAGE_URL,
            "profileImageUrl.contains=" + UPDATED_PROFILE_IMAGE_URL
        );
    }

    @Test
    @Transactional
    void getAllUsersByProfileImageUrlNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where profileImageUrl does not contain
        defaultUserFiltering(
            "profileImageUrl.doesNotContain=" + UPDATED_PROFILE_IMAGE_URL,
            "profileImageUrl.doesNotContain=" + DEFAULT_PROFILE_IMAGE_URL
        );
    }

    @Test
    @Transactional
    void getAllUsersByMailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where mail equals to
        defaultUserFiltering("mail.equals=" + DEFAULT_MAIL, "mail.equals=" + UPDATED_MAIL);
    }

    @Test
    @Transactional
    void getAllUsersByMailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where mail in
        defaultUserFiltering("mail.in=" + DEFAULT_MAIL + "," + UPDATED_MAIL, "mail.in=" + UPDATED_MAIL);
    }

    @Test
    @Transactional
    void getAllUsersByMailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where mail is not null
        defaultUserFiltering("mail.specified=true", "mail.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByMailContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where mail contains
        defaultUserFiltering("mail.contains=" + DEFAULT_MAIL, "mail.contains=" + UPDATED_MAIL);
    }

    @Test
    @Transactional
    void getAllUsersByMailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where mail does not contain
        defaultUserFiltering("mail.doesNotContain=" + UPDATED_MAIL, "mail.doesNotContain=" + DEFAULT_MAIL);
    }

    @Test
    @Transactional
    void getAllUsersByPhoneNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where phoneNumber equals to
        defaultUserFiltering("phoneNumber.equals=" + DEFAULT_PHONE_NUMBER, "phoneNumber.equals=" + UPDATED_PHONE_NUMBER);
    }

    @Test
    @Transactional
    void getAllUsersByPhoneNumberIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where phoneNumber in
        defaultUserFiltering(
            "phoneNumber.in=" + DEFAULT_PHONE_NUMBER + "," + UPDATED_PHONE_NUMBER,
            "phoneNumber.in=" + UPDATED_PHONE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllUsersByPhoneNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where phoneNumber is not null
        defaultUserFiltering("phoneNumber.specified=true", "phoneNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByPhoneNumberContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where phoneNumber contains
        defaultUserFiltering("phoneNumber.contains=" + DEFAULT_PHONE_NUMBER, "phoneNumber.contains=" + UPDATED_PHONE_NUMBER);
    }

    @Test
    @Transactional
    void getAllUsersByPhoneNumberNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where phoneNumber does not contain
        defaultUserFiltering("phoneNumber.doesNotContain=" + UPDATED_PHONE_NUMBER, "phoneNumber.doesNotContain=" + DEFAULT_PHONE_NUMBER);
    }

    @Test
    @Transactional
    void getAllUsersByPasswordIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where password equals to
        defaultUserFiltering("password.equals=" + DEFAULT_PASSWORD, "password.equals=" + UPDATED_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByPasswordIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where password in
        defaultUserFiltering("password.in=" + DEFAULT_PASSWORD + "," + UPDATED_PASSWORD, "password.in=" + UPDATED_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByPasswordIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where password is not null
        defaultUserFiltering("password.specified=true", "password.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByPasswordContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where password contains
        defaultUserFiltering("password.contains=" + DEFAULT_PASSWORD, "password.contains=" + UPDATED_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByPasswordNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where password does not contain
        defaultUserFiltering("password.doesNotContain=" + UPDATED_PASSWORD, "password.doesNotContain=" + DEFAULT_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByOldPasswordIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where oldPassword equals to
        defaultUserFiltering("oldPassword.equals=" + DEFAULT_OLD_PASSWORD, "oldPassword.equals=" + UPDATED_OLD_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByOldPasswordIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where oldPassword in
        defaultUserFiltering(
            "oldPassword.in=" + DEFAULT_OLD_PASSWORD + "," + UPDATED_OLD_PASSWORD,
            "oldPassword.in=" + UPDATED_OLD_PASSWORD
        );
    }

    @Test
    @Transactional
    void getAllUsersByOldPasswordIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where oldPassword is not null
        defaultUserFiltering("oldPassword.specified=true", "oldPassword.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByOldPasswordContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where oldPassword contains
        defaultUserFiltering("oldPassword.contains=" + DEFAULT_OLD_PASSWORD, "oldPassword.contains=" + UPDATED_OLD_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByOldPasswordNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where oldPassword does not contain
        defaultUserFiltering("oldPassword.doesNotContain=" + UPDATED_OLD_PASSWORD, "oldPassword.doesNotContain=" + DEFAULT_OLD_PASSWORD);
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt equals to
        defaultUserFiltering("lastLoginAt.equals=" + DEFAULT_LAST_LOGIN_AT, "lastLoginAt.equals=" + UPDATED_LAST_LOGIN_AT);
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt in
        defaultUserFiltering(
            "lastLoginAt.in=" + DEFAULT_LAST_LOGIN_AT + "," + UPDATED_LAST_LOGIN_AT,
            "lastLoginAt.in=" + UPDATED_LAST_LOGIN_AT
        );
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt is not null
        defaultUserFiltering("lastLoginAt.specified=true", "lastLoginAt.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt is greater than or equal to
        defaultUserFiltering(
            "lastLoginAt.greaterThanOrEqual=" + DEFAULT_LAST_LOGIN_AT,
            "lastLoginAt.greaterThanOrEqual=" + UPDATED_LAST_LOGIN_AT
        );
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt is less than or equal to
        defaultUserFiltering(
            "lastLoginAt.lessThanOrEqual=" + DEFAULT_LAST_LOGIN_AT,
            "lastLoginAt.lessThanOrEqual=" + SMALLER_LAST_LOGIN_AT
        );
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt is less than
        defaultUserFiltering("lastLoginAt.lessThan=" + UPDATED_LAST_LOGIN_AT, "lastLoginAt.lessThan=" + DEFAULT_LAST_LOGIN_AT);
    }

    @Test
    @Transactional
    void getAllUsersByLastLoginAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where lastLoginAt is greater than
        defaultUserFiltering("lastLoginAt.greaterThan=" + SMALLER_LAST_LOGIN_AT, "lastLoginAt.greaterThan=" + DEFAULT_LAST_LOGIN_AT);
    }

    @Test
    @Transactional
    void getAllUsersByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where isActive equals to
        defaultUserFiltering("isActive.equals=" + DEFAULT_IS_ACTIVE, "isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllUsersByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where isActive in
        defaultUserFiltering("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE, "isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllUsersByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where isActive is not null
        defaultUserFiltering("isActive.specified=true", "isActive.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByIsVerifiedIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where isVerified equals to
        defaultUserFiltering("isVerified.equals=" + DEFAULT_IS_VERIFIED, "isVerified.equals=" + UPDATED_IS_VERIFIED);
    }

    @Test
    @Transactional
    void getAllUsersByIsVerifiedIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where isVerified in
        defaultUserFiltering("isVerified.in=" + DEFAULT_IS_VERIFIED + "," + UPDATED_IS_VERIFIED, "isVerified.in=" + UPDATED_IS_VERIFIED);
    }

    @Test
    @Transactional
    void getAllUsersByIsVerifiedIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where isVerified is not null
        defaultUserFiltering("isVerified.specified=true", "isVerified.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByVerificationTokenIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where verificationToken equals to
        defaultUserFiltering(
            "verificationToken.equals=" + DEFAULT_VERIFICATION_TOKEN,
            "verificationToken.equals=" + UPDATED_VERIFICATION_TOKEN
        );
    }

    @Test
    @Transactional
    void getAllUsersByVerificationTokenIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where verificationToken in
        defaultUserFiltering(
            "verificationToken.in=" + DEFAULT_VERIFICATION_TOKEN + "," + UPDATED_VERIFICATION_TOKEN,
            "verificationToken.in=" + UPDATED_VERIFICATION_TOKEN
        );
    }

    @Test
    @Transactional
    void getAllUsersByVerificationTokenIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where verificationToken is not null
        defaultUserFiltering("verificationToken.specified=true", "verificationToken.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByVerificationTokenContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where verificationToken contains
        defaultUserFiltering(
            "verificationToken.contains=" + DEFAULT_VERIFICATION_TOKEN,
            "verificationToken.contains=" + UPDATED_VERIFICATION_TOKEN
        );
    }

    @Test
    @Transactional
    void getAllUsersByVerificationTokenNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where verificationToken does not contain
        defaultUserFiltering(
            "verificationToken.doesNotContain=" + UPDATED_VERIFICATION_TOKEN,
            "verificationToken.doesNotContain=" + DEFAULT_VERIFICATION_TOKEN
        );
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetToken equals to
        defaultUserFiltering("resetToken.equals=" + DEFAULT_RESET_TOKEN, "resetToken.equals=" + UPDATED_RESET_TOKEN);
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetToken in
        defaultUserFiltering("resetToken.in=" + DEFAULT_RESET_TOKEN + "," + UPDATED_RESET_TOKEN, "resetToken.in=" + UPDATED_RESET_TOKEN);
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetToken is not null
        defaultUserFiltering("resetToken.specified=true", "resetToken.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetToken contains
        defaultUserFiltering("resetToken.contains=" + DEFAULT_RESET_TOKEN, "resetToken.contains=" + UPDATED_RESET_TOKEN);
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetToken does not contain
        defaultUserFiltering("resetToken.doesNotContain=" + UPDATED_RESET_TOKEN, "resetToken.doesNotContain=" + DEFAULT_RESET_TOKEN);
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry equals to
        defaultUserFiltering(
            "resetTokenExpiry.equals=" + DEFAULT_RESET_TOKEN_EXPIRY,
            "resetTokenExpiry.equals=" + UPDATED_RESET_TOKEN_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry in
        defaultUserFiltering(
            "resetTokenExpiry.in=" + DEFAULT_RESET_TOKEN_EXPIRY + "," + UPDATED_RESET_TOKEN_EXPIRY,
            "resetTokenExpiry.in=" + UPDATED_RESET_TOKEN_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry is not null
        defaultUserFiltering("resetTokenExpiry.specified=true", "resetTokenExpiry.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry is greater than or equal to
        defaultUserFiltering(
            "resetTokenExpiry.greaterThanOrEqual=" + DEFAULT_RESET_TOKEN_EXPIRY,
            "resetTokenExpiry.greaterThanOrEqual=" + UPDATED_RESET_TOKEN_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry is less than or equal to
        defaultUserFiltering(
            "resetTokenExpiry.lessThanOrEqual=" + DEFAULT_RESET_TOKEN_EXPIRY,
            "resetTokenExpiry.lessThanOrEqual=" + SMALLER_RESET_TOKEN_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry is less than
        defaultUserFiltering(
            "resetTokenExpiry.lessThan=" + UPDATED_RESET_TOKEN_EXPIRY,
            "resetTokenExpiry.lessThan=" + DEFAULT_RESET_TOKEN_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByResetTokenExpiryIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where resetTokenExpiry is greater than
        defaultUserFiltering(
            "resetTokenExpiry.greaterThan=" + SMALLER_RESET_TOKEN_EXPIRY,
            "resetTokenExpiry.greaterThan=" + DEFAULT_RESET_TOKEN_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorCode equals to
        defaultUserFiltering("twoFactorCode.equals=" + DEFAULT_TWO_FACTOR_CODE, "twoFactorCode.equals=" + UPDATED_TWO_FACTOR_CODE);
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorCode in
        defaultUserFiltering(
            "twoFactorCode.in=" + DEFAULT_TWO_FACTOR_CODE + "," + UPDATED_TWO_FACTOR_CODE,
            "twoFactorCode.in=" + UPDATED_TWO_FACTOR_CODE
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorCode is not null
        defaultUserFiltering("twoFactorCode.specified=true", "twoFactorCode.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorCode contains
        defaultUserFiltering("twoFactorCode.contains=" + DEFAULT_TWO_FACTOR_CODE, "twoFactorCode.contains=" + UPDATED_TWO_FACTOR_CODE);
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorCode does not contain
        defaultUserFiltering(
            "twoFactorCode.doesNotContain=" + UPDATED_TWO_FACTOR_CODE,
            "twoFactorCode.doesNotContain=" + DEFAULT_TWO_FACTOR_CODE
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry equals to
        defaultUserFiltering("twoFactorExpiry.equals=" + DEFAULT_TWO_FACTOR_EXPIRY, "twoFactorExpiry.equals=" + UPDATED_TWO_FACTOR_EXPIRY);
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry in
        defaultUserFiltering(
            "twoFactorExpiry.in=" + DEFAULT_TWO_FACTOR_EXPIRY + "," + UPDATED_TWO_FACTOR_EXPIRY,
            "twoFactorExpiry.in=" + UPDATED_TWO_FACTOR_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry is not null
        defaultUserFiltering("twoFactorExpiry.specified=true", "twoFactorExpiry.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry is greater than or equal to
        defaultUserFiltering(
            "twoFactorExpiry.greaterThanOrEqual=" + DEFAULT_TWO_FACTOR_EXPIRY,
            "twoFactorExpiry.greaterThanOrEqual=" + UPDATED_TWO_FACTOR_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry is less than or equal to
        defaultUserFiltering(
            "twoFactorExpiry.lessThanOrEqual=" + DEFAULT_TWO_FACTOR_EXPIRY,
            "twoFactorExpiry.lessThanOrEqual=" + SMALLER_TWO_FACTOR_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry is less than
        defaultUserFiltering(
            "twoFactorExpiry.lessThan=" + UPDATED_TWO_FACTOR_EXPIRY,
            "twoFactorExpiry.lessThan=" + DEFAULT_TWO_FACTOR_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByTwoFactorExpiryIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where twoFactorExpiry is greater than
        defaultUserFiltering(
            "twoFactorExpiry.greaterThan=" + SMALLER_TWO_FACTOR_EXPIRY,
            "twoFactorExpiry.greaterThan=" + DEFAULT_TWO_FACTOR_EXPIRY
        );
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt equals to
        defaultUserFiltering("createdAt.equals=" + DEFAULT_CREATED_AT, "createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt in
        defaultUserFiltering("createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT, "createdAt.in=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt is not null
        defaultUserFiltering("createdAt.specified=true", "createdAt.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt is greater than or equal to
        defaultUserFiltering("createdAt.greaterThanOrEqual=" + DEFAULT_CREATED_AT, "createdAt.greaterThanOrEqual=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt is less than or equal to
        defaultUserFiltering("createdAt.lessThanOrEqual=" + DEFAULT_CREATED_AT, "createdAt.lessThanOrEqual=" + SMALLER_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt is less than
        defaultUserFiltering("createdAt.lessThan=" + UPDATED_CREATED_AT, "createdAt.lessThan=" + DEFAULT_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByCreatedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where createdAt is greater than
        defaultUserFiltering("createdAt.greaterThan=" + SMALLER_CREATED_AT, "createdAt.greaterThan=" + DEFAULT_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt equals to
        defaultUserFiltering("updatedAt.equals=" + DEFAULT_UPDATED_AT, "updatedAt.equals=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt in
        defaultUserFiltering("updatedAt.in=" + DEFAULT_UPDATED_AT + "," + UPDATED_UPDATED_AT, "updatedAt.in=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt is not null
        defaultUserFiltering("updatedAt.specified=true", "updatedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt is greater than or equal to
        defaultUserFiltering("updatedAt.greaterThanOrEqual=" + DEFAULT_UPDATED_AT, "updatedAt.greaterThanOrEqual=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt is less than or equal to
        defaultUserFiltering("updatedAt.lessThanOrEqual=" + DEFAULT_UPDATED_AT, "updatedAt.lessThanOrEqual=" + SMALLER_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt is less than
        defaultUserFiltering("updatedAt.lessThan=" + UPDATED_UPDATED_AT, "updatedAt.lessThan=" + DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByUpdatedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where updatedAt is greater than
        defaultUserFiltering("updatedAt.greaterThan=" + SMALLER_UPDATED_AT, "updatedAt.greaterThan=" + DEFAULT_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt equals to
        defaultUserFiltering("deletedAt.equals=" + DEFAULT_DELETED_AT, "deletedAt.equals=" + UPDATED_DELETED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt in
        defaultUserFiltering("deletedAt.in=" + DEFAULT_DELETED_AT + "," + UPDATED_DELETED_AT, "deletedAt.in=" + UPDATED_DELETED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt is not null
        defaultUserFiltering("deletedAt.specified=true", "deletedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt is greater than or equal to
        defaultUserFiltering("deletedAt.greaterThanOrEqual=" + DEFAULT_DELETED_AT, "deletedAt.greaterThanOrEqual=" + UPDATED_DELETED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt is less than or equal to
        defaultUserFiltering("deletedAt.lessThanOrEqual=" + DEFAULT_DELETED_AT, "deletedAt.lessThanOrEqual=" + SMALLER_DELETED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt is less than
        defaultUserFiltering("deletedAt.lessThan=" + UPDATED_DELETED_AT, "deletedAt.lessThan=" + DEFAULT_DELETED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByDeletedAtIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        // Get all the userList where deletedAt is greater than
        defaultUserFiltering("deletedAt.greaterThan=" + SMALLER_DELETED_AT, "deletedAt.greaterThan=" + DEFAULT_DELETED_AT);
    }

    @Test
    @Transactional
    void getAllUsersByRolesIsEqualToSomething() throws Exception {
        Role roles;
        if (TestUtil.findAll(em, Role.class).isEmpty()) {
            userRepository.saveAndFlush(user);
            roles = RoleResourceIT.createEntity();
        } else {
            roles = TestUtil.findAll(em, Role.class).get(0);
        }
        em.persist(roles);
        em.flush();
        user.addRoles(roles);
        userRepository.saveAndFlush(user);
        Long rolesId = roles.getId();
        // Get all the userList where roles equals to rolesId
        defaultUserShouldBeFound("rolesId.equals=" + rolesId);

        // Get all the userList where roles equals to (rolesId + 1)
        defaultUserShouldNotBeFound("rolesId.equals=" + (rolesId + 1));
    }

    private void defaultUserFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultUserShouldBeFound(shouldBeFound);
        defaultUserShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultUserShouldBeFound(String filter) throws Exception {
        restUserMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(user.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].profileImageUrl").value(hasItem(DEFAULT_PROFILE_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].mail").value(hasItem(DEFAULT_MAIL)))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].password").value(hasItem(DEFAULT_PASSWORD)))
            .andExpect(jsonPath("$.[*].oldPassword").value(hasItem(DEFAULT_OLD_PASSWORD)))
            .andExpect(jsonPath("$.[*].lastLoginAt").value(hasItem(DEFAULT_LAST_LOGIN_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED)))
            .andExpect(jsonPath("$.[*].verificationToken").value(hasItem(DEFAULT_VERIFICATION_TOKEN)))
            .andExpect(jsonPath("$.[*].resetToken").value(hasItem(DEFAULT_RESET_TOKEN)))
            .andExpect(jsonPath("$.[*].resetTokenExpiry").value(hasItem(DEFAULT_RESET_TOKEN_EXPIRY.toString())))
            .andExpect(jsonPath("$.[*].twoFactorCode").value(hasItem(DEFAULT_TWO_FACTOR_CODE)))
            .andExpect(jsonPath("$.[*].twoFactorExpiry").value(hasItem(DEFAULT_TWO_FACTOR_EXPIRY.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())))
            .andExpect(jsonPath("$.[*].deletedAt").value(hasItem(DEFAULT_DELETED_AT.toString())));

        // Check, that the count call also returns 1
        restUserMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultUserShouldNotBeFound(String filter) throws Exception {
        restUserMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restUserMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingUser() throws Exception {
        // Get the user
        restUserMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingUser() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        userSearchRepository.save(user);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());

        // Update the user
        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedUser are not directly saved in db
        em.detach(updatedUser);
        updatedUser
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .profileImageUrl(UPDATED_PROFILE_IMAGE_URL)
            .mail(UPDATED_MAIL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .password(UPDATED_PASSWORD)
            .oldPassword(UPDATED_OLD_PASSWORD)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .isVerified(UPDATED_IS_VERIFIED)
            .verificationToken(UPDATED_VERIFICATION_TOKEN)
            .resetToken(UPDATED_RESET_TOKEN)
            .resetTokenExpiry(UPDATED_RESET_TOKEN_EXPIRY)
            .twoFactorCode(UPDATED_TWO_FACTOR_CODE)
            .twoFactorExpiry(UPDATED_TWO_FACTOR_EXPIRY)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .deletedAt(UPDATED_DELETED_AT);
        UserDTO userDTO = userMapper.toDto(updatedUser);

        restUserMockMvc
            .perform(put(ENTITY_API_URL_ID, userDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isOk());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserToMatchAllProperties(updatedUser);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<User> userSearchList = Streamable.of(userSearchRepository.findAll()).toList();
                User testUserSearch = userSearchList.get(searchDatabaseSizeAfter - 1);

                assertUserAllPropertiesEquals(testUserSearch, updatedUser);
            });
    }

    @Test
    @Transactional
    void putNonExistingUser() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        user.setId(longCount.incrementAndGet());

        // Create the User
        UserDTO userDTO = userMapper.toDto(user);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserMockMvc
            .perform(put(ENTITY_API_URL_ID, userDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isBadRequest());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchUser() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        user.setId(longCount.incrementAndGet());

        // Create the User
        UserDTO userDTO = userMapper.toDto(user);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(userDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamUser() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        user.setId(longCount.incrementAndGet());

        // Create the User
        UserDTO userDTO = userMapper.toDto(user);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateUserWithPatch() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the user using partial update
        User partialUpdatedUser = new User();
        partialUpdatedUser.setId(user.getId());

        partialUpdatedUser
            .lastName(UPDATED_LAST_NAME)
            .profileImageUrl(UPDATED_PROFILE_IMAGE_URL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .oldPassword(UPDATED_OLD_PASSWORD)
            .verificationToken(UPDATED_VERIFICATION_TOKEN)
            .twoFactorCode(UPDATED_TWO_FACTOR_CODE)
            .updatedAt(UPDATED_UPDATED_AT)
            .deletedAt(UPDATED_DELETED_AT);

        restUserMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUser.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUser))
            )
            .andExpect(status().isOk());

        // Validate the User in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedUser, user), getPersistedUser(user));
    }

    @Test
    @Transactional
    void fullUpdateUserWithPatch() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the user using partial update
        User partialUpdatedUser = new User();
        partialUpdatedUser.setId(user.getId());

        partialUpdatedUser
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .profileImageUrl(UPDATED_PROFILE_IMAGE_URL)
            .mail(UPDATED_MAIL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .password(UPDATED_PASSWORD)
            .oldPassword(UPDATED_OLD_PASSWORD)
            .lastLoginAt(UPDATED_LAST_LOGIN_AT)
            .isActive(UPDATED_IS_ACTIVE)
            .isVerified(UPDATED_IS_VERIFIED)
            .verificationToken(UPDATED_VERIFICATION_TOKEN)
            .resetToken(UPDATED_RESET_TOKEN)
            .resetTokenExpiry(UPDATED_RESET_TOKEN_EXPIRY)
            .twoFactorCode(UPDATED_TWO_FACTOR_CODE)
            .twoFactorExpiry(UPDATED_TWO_FACTOR_EXPIRY)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT)
            .deletedAt(UPDATED_DELETED_AT);

        restUserMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedUser.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedUser))
            )
            .andExpect(status().isOk());

        // Validate the User in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserUpdatableFieldsEquals(partialUpdatedUser, getPersistedUser(partialUpdatedUser));
    }

    @Test
    @Transactional
    void patchNonExistingUser() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        user.setId(longCount.incrementAndGet());

        // Create the User
        UserDTO userDTO = userMapper.toDto(user);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restUserMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, userDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchUser() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        user.setId(longCount.incrementAndGet());

        // Create the User
        UserDTO userDTO = userMapper.toDto(user);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(userDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamUser() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        user.setId(longCount.incrementAndGet());

        // Create the User
        UserDTO userDTO = userMapper.toDto(user);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restUserMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(userDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the User in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteUser() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);
        userRepository.save(user);
        userSearchRepository.save(user);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the user
        restUserMockMvc
            .perform(delete(ENTITY_API_URL_ID, user.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchUser() throws Exception {
        // Initialize the database
        insertedUser = userRepository.saveAndFlush(user);
        userSearchRepository.save(user);

        // Search the user
        restUserMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + user.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(user.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].profileImageUrl").value(hasItem(DEFAULT_PROFILE_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].mail").value(hasItem(DEFAULT_MAIL)))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].password").value(hasItem(DEFAULT_PASSWORD)))
            .andExpect(jsonPath("$.[*].oldPassword").value(hasItem(DEFAULT_OLD_PASSWORD)))
            .andExpect(jsonPath("$.[*].lastLoginAt").value(hasItem(DEFAULT_LAST_LOGIN_AT.toString())))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)))
            .andExpect(jsonPath("$.[*].isVerified").value(hasItem(DEFAULT_IS_VERIFIED)))
            .andExpect(jsonPath("$.[*].verificationToken").value(hasItem(DEFAULT_VERIFICATION_TOKEN)))
            .andExpect(jsonPath("$.[*].resetToken").value(hasItem(DEFAULT_RESET_TOKEN)))
            .andExpect(jsonPath("$.[*].resetTokenExpiry").value(hasItem(DEFAULT_RESET_TOKEN_EXPIRY.toString())))
            .andExpect(jsonPath("$.[*].twoFactorCode").value(hasItem(DEFAULT_TWO_FACTOR_CODE)))
            .andExpect(jsonPath("$.[*].twoFactorExpiry").value(hasItem(DEFAULT_TWO_FACTOR_EXPIRY.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())))
            .andExpect(jsonPath("$.[*].deletedAt").value(hasItem(DEFAULT_DELETED_AT.toString())));
    }

    protected long getRepositoryCount() {
        return userRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected User getPersistedUser(User user) {
        return userRepository.findById(user.getId()).orElseThrow();
    }

    protected void assertPersistedUserToMatchAllProperties(User expectedUser) {
        assertUserAllPropertiesEquals(expectedUser, getPersistedUser(expectedUser));
    }

    protected void assertPersistedUserToMatchUpdatableProperties(User expectedUser) {
        assertUserAllUpdatablePropertiesEquals(expectedUser, getPersistedUser(expectedUser));
    }
}
