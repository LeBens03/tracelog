import { useState } from 'react';
import { Play, Square, TrendingUp, TrendingDown, DollarSign } from 'lucide-react';
import { tracer } from '../telemetry/tracer';
import { SpanStatusCode } from '@opentelemetry/api';

const API_BASE_URL = 'http://localhost:8080/api';

const USERS = [
  { userId: '1', name: 'Alice' },
  { userId: '2', name: 'Bob' },
  { userId: '3', name: 'Charlie' },
  { userId: '4', name: 'David' },
  { userId: '5', name: 'Eva' },
  { userId: '6', name: 'Frank' },
  { userId: '7', name: 'Grace' },
  { userId: '8', name: 'Hannah' },
  { userId: '9', name: 'Ibrahim' },
  { userId: '10', name: 'Julia' }
];

const apiCall = async (userId, method, endpoint, body = null, spanName = '') => {
  const span = tracer.startSpan(spanName || `${method} ${endpoint}`, {
    attributes: { 'user.id': userId, 'http.method': method, 'http.url': `${API_BASE_URL}${endpoint}`, 'test.scenario': true }
  });
  try {
    const options = { method, headers: { 'Content-Type': 'application/json' } };
    if (body) options.body = JSON.stringify(body);

    const response = await fetch(`${API_BASE_URL}${endpoint}`, options);
    span.setAttribute('http.status_code', response.status);
    if (!response.ok) {
      span.setStatus({ code: SpanStatusCode.ERROR, message: `HTTP ${response.status}` });
      span.end();
      return null;
    }
    const data = method !== 'DELETE' ? await response.json() : null;
    span.setStatus({ code: SpanStatusCode.OK });
    span.end();
    return data;
  } catch (err) {
    span.recordException(err);
    span.setStatus({ code: SpanStatusCode.ERROR, message: err.message });
    span.end();
    throw err;
  }
};

export default function ScenarioRunner() {
  const [running, setRunning] = useState(false);
  const [logs, setLogs] = useState([]);
  const [stats, setStats] = useState({});
  const [actionsPerUser, setActionsPerUser] = useState(20);
  const [minExpensivePrice, setMinExpensivePrice] = useState(100);
  const [progress, setProgress] = useState({ current: 0, total: 0 });

  const addLog = (msg, type = 'info') =>
    setLogs(prev => [...prev, { message: msg, type, timestamp: new Date().toLocaleTimeString() }]);

  const randomProduct = () => ({
    id: `P${Date.now()}_${Math.random().toString(36).slice(2, 5)}`,
    name: `Product-${Math.floor(Math.random() * 100)}`,
    price: +(Math.random() * 195 + 5).toFixed(2),
    expirationDate: new Date(Date.now() + Math.floor(Math.random() * 365) * 24 * 60 * 60 * 1000)
      .toISOString().split('T')[0],
  });

  const runUserScenario = async (user) => {
    const counts = { read: 0, write: 0, expensive: 0 };
    const productIds = [];
    addLog(`🎭 Starting scenario for ${user.name}`);

    for (let i = 0; i < actionsPerUser; i++) {
      const action = Math.floor(Math.random() * 9);
      setProgress(prev => ({ ...prev, current: prev.current + 1 }));

      try {
        switch (action) {
          case 0:
            counts.read++;
            await apiCall(user.userId, 'GET', `/users/${user.userId}/products`, null, 'GET /products');
            break;
          case 1:
            if (productIds.length > 0) {
              counts.read++;
              const id = productIds[Math.floor(Math.random() * productIds.length)];
              await apiCall(user.userId, 'GET', `/users/${user.userId}/products/${id}`, null, 'GET /products/:id');
            }
            break;
          case 2:
            counts.write++;
            const newProd = randomProduct();
            await apiCall(user.userId, 'POST', `/users/${user.userId}/products`, newProd, 'POST /products');
            productIds.push(newProd.id);
            break;
          case 3:
            if (productIds.length > 0) {
              counts.write++;
              const idToUpdate = productIds[Math.floor(Math.random() * productIds.length)];
              const updated = randomProduct();
              updated.id = idToUpdate;
              await apiCall(user.userId, 'PUT', `/users/${user.userId}/products/${idToUpdate}`, updated, 'PUT /products/:id');
            }
            break;
          case 4:
            if (productIds.length > 0) {
              counts.write++;
              const idToDelete = productIds.splice(Math.floor(Math.random() * productIds.length), 1)[0];
              await apiCall(user.userId, 'DELETE', `/users/${user.userId}/products/${idToDelete}`, null, 'DELETE /products/:id');
            }
            break;
          default:
            counts.expensive++;
            await apiCall(user.userId, 'GET', `/users/${user.userId}/products/expensive?minPrice=${minExpensivePrice}`, null, 'GET /expensive_products');
            break;
        }
      } catch (err) {
        addLog(`❌ Error for ${user.name}: ${err.message}`, 'error');
      }

      await new Promise(r => setTimeout(r, 100 + Math.random() * 100));
    }

    setStats(prev => ({ ...prev, [user.userId]: counts }));
    addLog(`✅ ${user.name}: Read=${counts.read}, Write=${counts.write}, Expensive=${counts.expensive}`, 'success');
  };

  const runAllScenarios = async () => {
    setRunning(true);
    setLogs([]);
    setStats({});
    setProgress({ current: 0, total: USERS.length * actionsPerUser });
    addLog('🚀 Starting frontend simulation...');

    for (const user of USERS) {
      await runUserScenario(user);
      await new Promise(r => setTimeout(r, 300));
    }

    addLog('🎉 Simulation completed!');
    setRunning(false);
  };

  const progressPercent = progress.total > 0 ? (progress.current / progress.total) * 100 : 0;

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 p-6">
      <div className="max-w-7xl mx-auto">
        <div className="bg-white rounded-lg shadow-lg p-6 mb-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-800">Test Scenario Runner</h1>
              <p className="text-gray-600 mt-1">Run frontend simulation with backend users</p>
            </div>
            <div className="flex items-center gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Actions per user</label>
                <input type="number" value={actionsPerUser} onChange={e => setActionsPerUser(+e.target.value)} min={5} max={50} className="w-24 px-3 py-2 border border-gray-300 rounded-lg" disabled={running} />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Min expensive price</label>
                <input type="number" value={minExpensivePrice} onChange={e => setMinExpensivePrice(+e.target.value)} min={1} className="w-24 px-3 py-2 border border-gray-300 rounded-lg" disabled={running} />
              </div>
              <button onClick={running ? null : runAllScenarios} disabled={running} className={`px-6 py-3 rounded-lg font-medium flex items-center gap-2 ${running ? 'bg-red-600 text-white' : 'bg-green-600 hover:bg-green-700 text-white'}`}>
                <Play size={20} /> Run Simulation
              </button>
            </div>
          </div>

          {running && (
            <div className="mt-4">
              <div className="flex justify-between text-sm text-gray-600 mb-1">
                <span>Progress: {progress.current} / {progress.total} actions</span>
                <span>{progressPercent.toFixed(1)}%</span>
              </div>
              <div className="w-full bg-gray-200 rounded-full h-3">
                <div className="bg-green-600 h-3 rounded-full transition-all duration-300" style={{ width: `${progressPercent}%` }} />
              </div>
            </div>
          )}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white rounded-lg shadow-lg p-6">
            <h2 className="text-xl font-bold text-gray-800 mb-4">User Actions</h2>
            <div className="space-y-3 max-h-96 overflow-y-auto">
              {USERS.map(user => (
                <div key={user.userId} className="border border-gray-200 rounded-lg p-4">
                  <h3 className="font-semibold text-gray-800">{user.name}</h3>
                  {stats[user.userId] && (
                    <div className="flex gap-4 text-xs text-gray-500 mt-1">
                      <span className="flex items-center gap-1"><TrendingUp size={12} /> Read: {stats[user.userId].read}</span>
                      <span className="flex items-center gap-1"><TrendingDown size={12} /> Write: {stats[user.userId].write}</span>
                      <span className="flex items-center gap-1"><DollarSign size={12} /> Expensive: {stats[user.userId].expensive}</span>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>

          <div className="bg-white rounded-lg shadow-lg p-6">
            <h2 className="text-xl font-bold text-gray-800 mb-4">Execution Logs</h2>
            <div className="bg-gray-900 text-gray-100 rounded-lg p-4 h-96 overflow-y-auto font-mono text-sm">
              {logs.length === 0 ? (
                <div className="text-gray-400 text-center py-8">No logs yet. Click "Run Simulation" to start.</div>
              ) : logs.map((log, idx) => (
                <div key={idx} className={log.type === 'error' ? 'text-red-400' : 'text-gray-300'}>
                  <span className="text-gray-500">[{log.timestamp}]</span> {log.message}
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}