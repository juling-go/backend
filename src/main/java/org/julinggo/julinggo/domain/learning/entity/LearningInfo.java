package org.julinggo.julinggo.domain.learning.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.julinggo.julinggo.domain.category.entity.Category;
import org.julinggo.julinggo.domain.user.entity.User;

@Entity
@Table(name = "LearningInfo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LearningInfo {
    
    @Id
    @Column(name = "user_id")
    private Long userId;
    
    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(name = "now_stage", nullable = false)
    private Integer nowStage;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
