import request from './request'
import { streamRequest, streamRequestPromise } from './streamRequest'

const baseUrl = `${process.env.NODE_ENV === 'production' ? 'http://150.158.3.53:8081' : 'http://localhost:8081'}`;

// AI聊天（流式）
export function chatAiStream(data, onMessage, onError, onComplete) {
  const url = `${baseUrl}/api/ai/chat-stream`;
  return streamRequest(url, data, onMessage, onError, onComplete);
}

// 兼容旧版接口，内部使用流式接口
// 注意：此方法会将流式响应收集为完整文本后返回，不推荐使用
// 建议直接使用chatAiStream方法实现流式输出
export function chatAi(data) {
  return new Promise((resolve, reject) => {
    let result = '';
    
    chatAiStream(data,
      (chunk) => {
        result += chunk;
      },
      (error) => {
        reject(error);
      },
      () => {
        resolve({
          data: {
            success: true,
            message: '聊天成功',
            data: {
              content: result
            }
          }
        });
      }
    );
  });
}

// 文本总结（流式）
export function summarizeTextStream(data, onMessage, onError, onComplete) {
  const url = `${baseUrl}/api/ai/summarize`;
  return streamRequest(url, data, onMessage, onError, onComplete);
}

// 文本总结
export function summarizeText(text) {
  const url = `${baseUrl}/api/ai/summarize`;
  return streamRequestPromise(url, { text })
    .then(result => ({
      data: {
        success: true,
        message: '总结成功',
        data: { summary: result }
      }
    }))
    .catch(error => ({
      data: {
        success: false,
        message: '总结失败',
        error: error.message
      }
    }));
}

// 文本翻译（流式）
export function translateTextStream(data, onMessage, onError, onComplete) {
  const url = `${baseUrl}/api/ai/translate`;
  return streamRequest(url, data, onMessage, onError, onComplete);
}

// 文本翻译
export function translateText(text, targetLanguage) {
  const url = `${baseUrl}/api/ai/translate`;
  return streamRequestPromise(url, { text, targetLanguage })
    .then(result => ({
      data: {
        success: true,
        message: '翻译成功',
        data: { translation: result }
      }
    }))
    .catch(error => ({
      data: {
        success: false,
        message: '翻译失败',
        error: error.message
      }
    }));
}

// 代码生成（流式）
export function generateCodeStream(data, onMessage, onError, onComplete) {
  const url = `${baseUrl}/api/ai/generate-code`;
  return streamRequest(url, data, onMessage, onError, onComplete);
}

// 代码生成
export function generateCode(description, language) {
  const url = `${baseUrl}/api/ai/generate-code`;
  return streamRequestPromise(url, { description, language })
    .then(result => ({
      data: {
        success: true,
        message: '代码生成成功',
        data: { code: result }
      }
    }))
    .catch(error => ({
      data: {
        success: false,
        message: '代码生成失败',
        error: error.message
      }
    }));
}

// 文本分析（流式）
export function analyzeTextStream(data, onMessage, onError, onComplete) {
  const url = `${baseUrl}/api/ai/analyze`;
  return streamRequest(url, data, onMessage, onError, onComplete);
}

// 文本分析
export function analyzeText(text) {
  const url = `${baseUrl}/api/ai/analyze`;
  return streamRequestPromise(url, { text })
    .then(result => ({
      data: {
        success: true,
        message: '分析成功',
        data: { analysis: result }
      }
    }))
    .catch(error => ({
      data: {
        success: false,
        message: '分析失败',
        error: error.message
      }
    }));
}

// 获取聊天历史
export function getChatHistory(sessionId) {
  return request({
    url: `/api/ai/history/${sessionId}`,
    method: 'get'
  })
}

// 清空聊天历史
export function clearChatHistory(sessionId) {
  return request({
    url: `/api/ai/history/${sessionId}`,
    method: 'delete'
  })
}

// 获取AI功能列表
export function getAiFeatures() {
  return request({
    url: '/api/ai/features',
    method: 'get'
  })
}
