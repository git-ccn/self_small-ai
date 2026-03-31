// 通用流式请求函数
export function streamRequest(url, data, onMessage, onError, onComplete) {
  fetch(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json; charset=utf-8'
    },
    body: JSON.stringify(data)
  })
    .then(response => {
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      // 确保响应体存在
      if (!response.body) {
        throw new Error('Response body is null');
      }
      
      const reader = response.body.getReader();
      const decoder = new TextDecoder();
      let buffer = '';
      
      function readStream() {
        return reader.read()
          .then(({ done, value }) => {
            if (done) {
              // 处理缓冲区中剩余的内容
              if (buffer) {
                processBuffer(buffer);
              }
              onComplete && onComplete();
              return;
            }
            
            // 解码并添加到缓冲区
            buffer += decoder.decode(value, { stream: true });
            // 处理缓冲区
            processBuffer();
            return readStream();
          })
          .catch(error => {
            // 处理流读取过程中的错误
            console.error('流式读取错误:', error);
            onError && onError(error);
          });
      }
      
      // 处理缓冲区中的SSE事件
      function processBuffer() {
        // SSE事件以\n\n分隔
        const eventDelimiter = '\n\n';
        let eventEndIndex;
        
        // 处理所有完整的SSE事件
        while ((eventEndIndex = buffer.indexOf(eventDelimiter)) !== -1) {
          const event = buffer.substring(0, eventEndIndex);
          // 更新缓冲区，只保留未处理的内容
          buffer = buffer.substring(eventEndIndex + eventDelimiter.length);
          
          // 处理单个SSE事件
          processSseEvent(event);
        }
      }
      
      // 处理单个SSE事件
      function processSseEvent(event) {
        // 按行分割事件
        const lines = event.split('\n');
        
        // 处理每一行
        lines.forEach(line => {
          line = line;
          if (!line) return;
          
          // 检查是否是data行
          if (line.startsWith('data:')) {
            // 提取data内容
            let dataContent = line.substring(5);
            
            // 跳过结束标记
            if (dataContent === '[DONE]') {
              return;
            }
            if(dataContent === ''){
              dataContent = ' '
            }
            
            // 将内容传递给回调
            if (dataContent && onMessage) {
              onMessage(dataContent);
            }
          }
        });
      }
      
      // 开始读取流
      return readStream();
    })
    .catch(error => {
      console.error('流式请求错误:', error);
      onError && onError(error);
    });
}

// 通用流式请求函数（返回Promise，收集所有数据）
export function streamRequestPromise(url, data) {
  return new Promise((resolve, reject) => {
    let result = '';
    
    streamRequest(url, data,
      (chunk) => {
        result += chunk;
      },
      (error) => {
        reject(error);
      },
      () => {
        resolve(result);
      }
    );
  });
}