package com.example.demo.service;

import com.example.demo.entity.ChatRecordEntity;
import com.example.demo.repository.ChatRecordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 聊天记录Repository测试
 */
@DataJpaTest
@ActiveProfiles("test")
public class ChatRecordRepositoryTest {

    @Autowired
    private ChatRecordRepository chatRecordRepository;

    @Test
    public void testSaveAndFindChatRecord() {
        // 创建测试数据
        ChatRecordEntity entity = ChatRecordEntity.builder()
                .id("test-id-1")
                .name("测试聊天记录")
                .targetPerson("张三")
                .chatType("wechat")
                .content("测试聊天内容")
                .status(ChatRecordEntity.AnalysisStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // 保存到数据库
        ChatRecordEntity saved = chatRecordRepository.save(entity);

        // 验证保存结果
        assertThat(saved.getId()).isEqualTo("test-id-1");
        assertThat(saved.getName()).isEqualTo("测试聊天记录");

        // 从数据库查询
        Optional<ChatRecordEntity> found = chatRecordRepository.findById("test-id-1");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("测试聊天记录");
    }

    @Test
    public void testFindByStatus() {
        // 创建不同状态的测试数据
        ChatRecordEntity entity1 = ChatRecordEntity.builder()
                .id("test-id-2")
                .name("待分析记录")
                .targetPerson("李四")
                .chatType("qq")
                .content("测试内容1")
                .status(ChatRecordEntity.AnalysisStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        ChatRecordEntity entity2 = ChatRecordEntity.builder()
                .id("test-id-3")
                .name("已完成记录")
                .targetPerson("王五")
                .chatType("simple")
                .content("测试内容2")
                .status(ChatRecordEntity.AnalysisStatus.COMPLETED)
                .toneAnalysisJson("{\"tone\":\"轻松\"}")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        chatRecordRepository.save(entity1);
        chatRecordRepository.save(entity2);

        // 查询待分析记录
        List<ChatRecordEntity> pendingRecords = chatRecordRepository.findByStatus(ChatRecordEntity.AnalysisStatus.PENDING);
        assertThat(pendingRecords).hasSize(1);
        assertThat(pendingRecords.get(0).getName()).isEqualTo("待分析记录");

        // 查询已完成记录
        List<ChatRecordEntity> completedRecords = chatRecordRepository.findByStatus(ChatRecordEntity.AnalysisStatus.COMPLETED);
        assertThat(completedRecords).hasSize(1);
        assertThat(completedRecords.get(0).getName()).isEqualTo("已完成记录");
    }

    @Test
    public void testFindByTargetPerson() {
        // 创建测试数据
        ChatRecordEntity entity = ChatRecordEntity.builder()
                .id("test-id-4")
                .name("张三的聊天记录")
                .targetPerson("张三")
                .chatType("wechat")
                .content("测试内容")
                .status(ChatRecordEntity.AnalysisStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        chatRecordRepository.save(entity);

        // 查询目标人物的记录
        List<ChatRecordEntity> records = chatRecordRepository.findByTargetPersonContainingIgnoreCase("张三");
        assertThat(records).hasSize(1);
        assertThat(records.get(0).getTargetPerson()).isEqualTo("张三");
    }
}
