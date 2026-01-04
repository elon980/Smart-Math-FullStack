package com.example.SmartMathProjectBackend.repositories;

import com.example.SmartMathProjectBackend.entities.UserHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserHistoryRepository extends JpaRepository<UserHistory, Long> {


    @Query("SELECT uh FROM UserHistory uh WHERE uh.user.id = :userId ORDER BY uh.answerTime DESC LIMIT 20")
    List<UserHistory> findTop20ByUserIdOrderByAnswerTimeDesc(Long userId);


    Optional<UserHistory> findByUserIdAndQuestionId(Long userId, Long questionId);

    @Query("""
                SELECT true AS isCorrect
                FROM UserHistory uh
                WHERE uh.user.id = :userId
                GROUP BY uh.user.id
                HAVING COUNT(uh) = 1
            
                UNION
            
                SELECT uh.isCorrect
                FROM UserHistory uh
                WHERE uh.user.id = :userId
                AND uh.id != (SELECT MAX(uh2.id) FROM UserHistory uh2 WHERE uh2.user.id = :userId)
                ORDER BY uh.id DESC
                LIMIT 1
            """)
    Optional<Boolean> getPreviousAnswerCorrectness(@Param("userId") Long userId);

    @Query(value = """
             SELECT\s
                 q.topic as topicCode,
                 COUNT(uh.id) as totalAsked,
                 SUM(IF(uh.is_correct = true, 1, 0)) as totalCorrect,
                 MIN(IF(uh.is_correct = true, TIMESTAMPDIFF(SECOND, uh.send_time, uh.answer_time), NULL)) as bestTimeSeconds,
                 AVG(IF(uh.is_correct = true, TIMESTAMPDIFF(SECOND, uh.send_time, uh.answer_time), NULL)) as avgTimeSeconds
             FROM\s
                 user_history uh
             JOIN\s
                 question q ON uh.question_id = q.id
             JOIN
                 user u ON uh.user_id = u.id
             WHERE\s
                 u.token = :token
                 AND uh.answer_time IS NOT NULL
             GROUP BY\s
                 q.topic
            \s""", nativeQuery = true)
    List<Object[]> getUserTopicStatsByToken(@Param("token") String token);

    @Query(value = """
             SELECT\s
                 q.topic as topicCode,
                 COUNT(uh.id) as totalAsked,
                 SUM(IF(uh.is_correct = true, 1, 0)) as totalCorrect,
                 MIN(IF(uh.is_correct = true, TIMESTAMPDIFF(SECOND, uh.send_time, uh.answer_time), NULL)) as bestTimeSeconds,
                 AVG(IF(uh.is_correct = true, TIMESTAMPDIFF(SECOND, uh.send_time, uh.answer_time), NULL)) as avgTimeSeconds
             FROM\s
                 user_history uh
             JOIN\s
                 question q ON uh.question_id = q.id
             WHERE\s
                 uh.answer_time IS NOT NULL
             GROUP BY\s
                 q.topic
            \s""", nativeQuery = true)
    List<Object[]> getAllUsersTopicStats();




    @Query("SELECT uh FROM UserHistory uh WHERE uh.user.id = :userId")
    List<UserHistory> findByUserId(@Param("userId") Long userId);





}









