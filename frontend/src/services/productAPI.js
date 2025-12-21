import { tracer } from '../telemetry/tracer';
import { SpanStatusCode } from '@opentelemetry/api';

const API_BASE_URL = "/api";

const tracedFetch = async (url, options = {}, spanName, userId) => {
  const span = tracer.startSpan(spanName, {
    attributes: {
      'http.method': options.method || 'GET',
      'http.url': url,
      'user.id': userId,
      'component': 'frontend-api',
      'operation.type': options.method === 'GET' ? 'read' : 'write'
    }
  });

  try {
    span.addEvent('request.start', { url });

    const response = await fetch(url, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      }
    });

    span.setAttribute('http.status_code', response.status);
    span.addEvent('request.complete', {
      status: response.status,
      statusText: response.statusText
    });

    if (!response.ok) {
      span.setStatus({
        code: SpanStatusCode.ERROR,
        message: `HTTP ${response.status}: ${response.statusText}`
      });
      span.addEvent('request.error', {
        status: response.status,
        message: response.statusText
      });
      throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }

    const data = options.method === 'DELETE' ? null : await response.json();
    span.addEvent('response.parsed');
    span.setStatus({ code: SpanStatusCode.OK });
    span.end();

    return data;
  } catch (error) {
    span.setStatus({
      code: SpanStatusCode.ERROR,
      message: error.message
    });
    span.recordException(error);
    span.addEvent('request.failed', { error: error.message });
    span.end();
    throw error;
  }
};

export const ProductAPI = {
  getAllProducts: (userId) =>
    tracedFetch(`${API_BASE_URL}/users/${userId}/products`, {}, 'GET /products', userId),

  getProductById: (userId, productId) =>
    tracedFetch(`${API_BASE_URL}/users/${userId}/products/${productId}`, {}, 'GET /products/:id', userId),

  addProduct: (userId, product) =>
    tracedFetch(`${API_BASE_URL}/users/${userId}/products`, {
      method: 'POST',
      body: JSON.stringify(product)
    }, 'POST /products', userId),

  updateProduct: (userId, productId, product) =>
    tracedFetch(`${API_BASE_URL}/users/${userId}/products/${productId}`, {
      method: 'PUT',
      body: JSON.stringify(product)
    }, 'PUT /products/:id', userId),

  deleteProduct: (userId, productId) =>
    tracedFetch(`${API_BASE_URL}/users/${userId}/products/${productId}`, {
      method: 'DELETE'
    }, 'DELETE /products/:id', userId),

  searchExpensiveProducts: (userId, minPrice) =>
    tracedFetch(`${API_BASE_URL}/users/${userId}/products/expensive?minPrice=${minPrice}`, {}, 'GET /products/expensive', userId)
};