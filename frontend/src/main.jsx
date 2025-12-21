// IMPORTANT: Import OpenTelemetry tracer BEFORE anything else
// This ensures all HTTP requests are automatically instrumented
import './telemetry/tracer';

import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import App from './App.jsx';
import TestPage from './pages/TestPage.jsx';
import './index.css';

console.log('Application starting with OpenTelemetry instrumentation...');
console.log('Traces will be exported to: http://localhost:4318/v1/traces');
console.log('View traces in Jaeger UI: http://localhost:16686');

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<App />} />
        <Route path="/test" element={<TestPage />} />
      </Routes>
    </BrowserRouter>
  </React.StrictMode>
);