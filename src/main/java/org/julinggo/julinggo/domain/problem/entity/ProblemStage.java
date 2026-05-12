package org.julinggo.julinggo.domain.problem.entity;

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
import org.julinggo.julinggo.domain.stage.entity.Stage;
import org.julinggo.julinggo.global.common.entity.BaseTimeEntity;

@Entity
@Table(name = "ProblemStage")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProblemStage extends BaseTimeEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "problem_stage_id")
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;
    
    @Column(name = "active", nullable = false)
    private Boolean active;
    
    @Column(name = "`index`", nullable = false)
    private Integer index;
}
