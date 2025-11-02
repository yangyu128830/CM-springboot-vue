// API响应处理工具
export const ApiResponse = {
  // 检查响应是否成功
  isSuccess(response) {
    return response.data && response.data.code === 0;
  },

  // 获取响应数据
  getData(response) {
    return response.data ? response.data.data : null;
  },

  // 获取响应消息
  getMessage(response) {
    return response.data ? response.data.message : null;
  },

  // 处理API错误
  handleError(error, defaultMessage = '操作失败，请重试') {
    console.error('API错误:', error);

    let errorMessage = defaultMessage;

    if (error.response) {
      // 服务器返回了错误响应
      const responseData = error.response.data;
      if (responseData && responseData.message) {
        errorMessage = responseData.message;
      } else {
        // 根据HTTP状态码处理
        switch (error.response.status) {
          case 401:
            errorMessage = '登录已过期，请重新登录';
            // 可以在这里添加自动跳转到登录页的逻辑
            break;
          case 403:
            errorMessage = '权限不足';
            break;
          case 404:
            errorMessage = '请求的资源不存在';
            break;
          case 413:
            errorMessage = '文件过大';
            break;
          case 422:
            errorMessage = '请求参数错误';
            break;
          case 500:
          case 502:
          case 503:
            errorMessage = '服务器错误，请稍后重试';
            break;
          default:
            errorMessage = `请求失败 (${error.response.status})`;
        }
      }
    } else if (error.request) {
      // 网络错误
      errorMessage = '网络连接失败，请检查网络后重试';
    } else if (error.message) {
      // 其他错误
      errorMessage = error.message;
    }

    return errorMessage;
  }
};

// 导出一个便捷的API调用函数
export const apiCall = async (apiFunction, successCallback, errorCallback) => {
  try {
    const response = await apiFunction();
    if (ApiResponse.isSuccess(response)) {
      if (successCallback) {
        successCallback(ApiResponse.getData(response), ApiResponse.getMessage(response));
      }
      return { success: true, data: ApiResponse.getData(response), message: ApiResponse.getMessage(response) };
    } else {
      const errorMessage = ApiResponse.getMessage(response) || '操作失败';
      if (errorCallback) {
        errorCallback(errorMessage);
      }
      return { success: false, message: errorMessage };
    }
  } catch (error) {
    const errorMessage = ApiResponse.handleError(error);
    if (errorCallback) {
      errorCallback(errorMessage);
    }
    return { success: false, message: errorMessage };
  }
};
