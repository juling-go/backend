package org.julinggo.julinggo.domain.curriculum.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Curricula")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Curriculum {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "curriculum_id")
    private Long id;
    
    // index는 DB 예약어일 확률이 높아 이스케이프 처리
    @Column(name = "`index`", nullable = false)
    private Integer index;
    
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    @Column(name = "description", nullable = false, length = 1000)
    private String description;
}
