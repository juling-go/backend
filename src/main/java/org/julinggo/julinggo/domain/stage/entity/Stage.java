package org.julinggo.julinggo.domain.stage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.julinggo.julinggo.domain.category.entity.Category;
import org.julinggo.julinggo.domain.user.entity.DifficultyType;
import org.julinggo.julinggo.global.common.entity.BaseTimeEntity;

@Entity
@Table(name = "Stages")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Stage extends BaseTimeEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stage_id")
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "small_category_id", nullable = false)
    private Category smallCategory;
    
    @Column(name = "`index`", nullable = false)
    private Integer index;
    
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    @Column(name = "difficulty", nullable = false)
    private DifficultyType difficulty;
}