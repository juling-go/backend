package org.julinggo.julinggo.domain.problem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.julinggo.julinggo.global.common.entity.BaseTimeEntity;

@Entity
@Table(name = "Problems")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Problem extends BaseTimeEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "problems_id")
    private Long id;
    
    // Hibernate 6 JSON 자동 매핑 (Map 혹은 별도 DTO 클래스 사용 가능)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "problem_info", columnDefinition = "JSON", nullable = false)
    private Map<String, Object> problemInfo;
}