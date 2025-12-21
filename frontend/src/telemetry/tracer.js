import { WebTracerProvider } from '@opentelemetry/sdk-trace-web';
import { OTLPTraceExporter } from '@opentelemetry/exporter-trace-otlp-http';
import { BatchSpanProcessor } from '@opentelemetry/sdk-trace-web';
import { registerInstrumentations } from '@opentelemetry/instrumentation';
import { FetchInstrumentation } from '@opentelemetry/instrumentation-fetch';
import { XMLHttpRequestInstrumentation } from '@opentelemetry/instrumentation-xml-http-request';
import { ZoneContextManager } from '@opentelemetry/context-zone';
import { Resource } from '@opentelemetry/resources';
import { SemanticResourceAttributes } from '@opentelemetry/semantic-conventions';

/**
 * OpenTelemetry Configuration for Frontend Tracing
 */

// Create resource with service metadata
const resource = new Resource({
  [SemanticResourceAttributes.SERVICE_NAME]: 'product-management-frontend',
  [SemanticResourceAttributes.SERVICE_VERSION]: '1.0.0',
  [SemanticResourceAttributes.DEPLOYMENT_ENVIRONMENT]: 'development',
});

// Initialize the WebTracerProvider with resource
const provider = new WebTracerProvider({
  resource: resource,
});

// Configure OTLP exporter for Jaeger
const otlpExporter = new OTLPTraceExporter({
  url: 'http://localhost:4318/v1/traces',
  headers: {},
});

// Add BatchSpanProcessor
provider.addSpanProcessor(
  new BatchSpanProcessor(otlpExporter, {
    maxQueueSize: 100,
    maxExportBatchSize: 10,
    scheduledDelayMillis: 500,
    exportTimeoutMillis: 30000,
  })
);

// Register the provider globally
provider.register({
  contextManager: new ZoneContextManager(),
});

// Register automatic instrumentations with filtering
registerInstrumentations({
  instrumentations: [
    new FetchInstrumentation({
      propagateTraceHeaderCorsUrls: [
        /localhost:8080/,
        /127\.0\.0\.1:8080/,
      ],
      clearTimingResources: true,
      ignoreUrls: [
        /localhost:4318/,  // Don't trace OTLP exports
        /localhost:16686/, // Don't trace Jaeger UI
      ],
      applyCustomAttributesOnSpan: (span, request, result) => {
        if (request.url) {
          const url = new URL(request.url);
          
          // Only process URLs to our backend, not Jaeger
          if (url.hostname === 'localhost' && url.port === '8080') {
            span.setAttribute('http.target', url.pathname);
            span.setAttribute('http.host', url.host);
            
            const method = request.method || 'GET';
            span.setAttribute('operation.type', method === 'GET' ? 'read' : 'write');
          }
        }
      },
    }),
    
    new XMLHttpRequestInstrumentation({
      propagateTraceHeaderCorsUrls: [
        /localhost:8080/,
        /127\.0\.0\.1:8080/,
      ],
      // Also ignore Jaeger URLs for XHR
      ignoreUrls: [
        /localhost:4318/,
        /localhost:16686/,
      ],
    }),
  ],
});

// Export the tracer for manual instrumentation
export const tracer = provider.getTracer(
  'product-management-frontend',
  '1.0.0'
);

export { provider };

console.log('✅ OpenTelemetry initialized successfully');
console.log('📊 Service name:', 'product-management-frontend');
console.log('🎯 Traces will be exported to:', 'http://localhost:4318/v1/traces');
console.log('🔍 View traces in Jaeger at: http://localhost:16686');

// Utility functions
export const createSpan = (name, attributes = {}) => {
  return tracer.startSpan(name, {
    attributes: {
      'component': 'frontend',
      ...attributes,
    },
  });
};

export const recordError = (error, span) => {
  if (span) {
    span.recordException(error);
    span.setStatus({
      code: 2, // ERROR
      message: error.message,
    });
  }
};