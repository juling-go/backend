package org.julinggo.julinggo.domain.user.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.julinggo.julinggo.domain.learning.entity.LearningInfo;
import org.julinggo.julinggo.global.common.entity.BaseTimeEntity;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseTimeEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;
    
    @Column(name = "provider", nullable = false)
    private ProviderType provider;
    
    @Column(name = "provider_id", nullable = false)
    private String providerId;
    
    @Column(name = "nickname", nullable = false, length = 20)
    private String nickname;
    
    @Column(name = "email", nullable = false, length = 320)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "grade", nullable = false)
    private GradeType grade;
    
    @Column(name = "goal", nullable = false, length = 100)
    private String goal;
    
    @Column(name = "active", nullable = false)
    private Boolean active;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private RoleType role = RoleType.USER;
    
    // 양방향 연관관계 (LearningInfo)
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private LearningInfo learningInfo;
    
    public User(String nickname, String email, ProviderType provider, String providerId) {
        this.nickname = nickname;
        this.email = email;
        this.provider = provider;
        this.providerId = providerId;
    }
}