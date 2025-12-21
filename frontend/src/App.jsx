import { useState } from 'react';
import { tracer } from './telemetry/tracer';
import { SpanStatusCode, context, trace } from '@opentelemetry/api';
import { ProductAPI } from './services/productAPI';
import { User, LogOut, Plus, Edit2, Trash2, Eye, Search } from 'lucide-react';

export default function App() {
  const [userId, setUserId] = useState('');
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showAddForm, setShowAddForm] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [searchId, setSearchId] = useState('');
  const [minExpensivePrice, setMinExpensivePrice] = useState(100); // default 100
  
  const [formData, setFormData] = useState({
    id: '',
    name: '',
    price: '',
    expirationDate: ''
  });

  /**
   * Handle user login with OpenTelemetry tracing
   * Creates a span to track login operations
   */
  const handleLogin = () => {
    const span = tracer.startSpan('user.login', {
      attributes: {
        'user.id': userId,
        'action': 'login',
        'component': 'authentication'
      }
    });

    return context.with(trace.setSpan(context.active(), span), () => {
      if (userId.trim()) {
        span.addEvent('login.success', {
          timestamp: Date.now(),
        });
        span.setStatus({ code: SpanStatusCode.OK });
        setIsLoggedIn(true);
        setError('');
        span.end();
        loadProducts();
      } else {
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: 'Empty user ID'
        });
        span.addEvent('login.failed', { reason: 'empty_user_id' });
        setError('Please enter a user ID');
        span.end();
      }
    });
  };

  /**
   * Handle user logout with tracing
   */
  const handleLogout = () => {
    const span = tracer.startSpan('user.logout', {
      attributes: {
        'user.id': userId,
        'action': 'logout',
        'session.duration': Date.now() // You can calculate actual session duration
      }
    });

    setIsLoggedIn(false);
    setUserId('');
    setProducts([]);
    setError('');
    
    span.addEvent('logout.success');
    span.setStatus({ code: SpanStatusCode.OK });
    span.end();
  };

  /**
   * Load all products with tracing
   * This is a READ operation - important for user profiling
   */
  const loadProducts = async () => {
    if (!userId) return;

    const span = tracer.startSpan('products.load', {
      attributes: {
        'user.id': userId,
        'action': 'list_products',
        'operation.type': 'read',
      }
    });

    setLoading(true);
    setError('');

    return context.with(trace.setSpan(context.active(), span), async () => {
      try {
        span.addEvent('loading.start');
        const data = await ProductAPI.getAllProducts(userId);
        
        setProducts(data || []);
        span.setAttribute('products.count', data?.length || 0);
        span.addEvent('products.loaded', { 
          count: data?.length || 0,
          timestamp: Date.now()
        });
        span.setStatus({ code: SpanStatusCode.OK });
      } catch (err) {
        setError(`Failed to load products: ${err.message}`);
        span.recordException(err);
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: err.message
        });
      } finally {
        setLoading(false);
        span.end();
      }
    });
  };

  /**
   * Search for a product by ID
   * READ operation for user profiling
   */
  const handleSearch = async () => {
    if (!searchId.trim()) {
      loadProducts();
      return;
    }

    const span = tracer.startSpan('product.search', {
      attributes: {
        'user.id': userId,
        'product.id': searchId,
        'action': 'search_product',
        'operation.type': 'read',
      }
    });

    setLoading(true);
    setError('');

    return context.with(trace.setSpan(context.active(), span), async () => {
      try {
        span.addEvent('search.start', { product_id: searchId });
        const product = await ProductAPI.getProductById(userId, searchId);
        
        setProducts([product]);
        span.addEvent('search.success', { found: true });
        span.setStatus({ code: SpanStatusCode.OK });
      } catch (err) {
        setError(`Product not found: ${err.message}`);
        span.recordException(err);
        span.addEvent('search.failed', { found: false });
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: err.message
        });
      } finally {
        setLoading(false);
        span.end();
      }
    });
  };

  /**
   * Add a new product
   * WRITE operation for user profiling
   */
  const handleAddProduct = async () => {
    const span = tracer.startSpan('product.add', {
      attributes: {
        'user.id': userId,
        'product.id': formData.id,
        'product.name': formData.name,
        'product.price': parseFloat(formData.price),
        'action': 'create_product',
        'operation.type': 'write',
      }
    });

    setLoading(true);
    setError('');

    return context.with(trace.setSpan(context.active(), span), async () => {
      try {
        span.addEvent('product.creation.start');
        await ProductAPI.addProduct(userId, formData);
        
        span.addEvent('product.created', { 
          productId: formData.id,
          productName: formData.name
        });
        span.setStatus({ code: SpanStatusCode.OK });
        
        setShowAddForm(false);
        resetForm();
        await loadProducts();
      } catch (err) {
        setError(`Failed to add product: ${err.message}`);
        span.recordException(err);
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: err.message
        });
      } finally {
        setLoading(false);
        span.end();
      }
    });
  };

  /**
   * Update an existing product
   * WRITE operation for user profiling
   */
  const handleUpdateProduct = async () => {
    const span = tracer.startSpan('product.update', {
      attributes: {
        'user.id': userId,
        'product.id': formData.id,
        'action': 'update_product',
        'operation.type': 'write',
      }
    });

    setLoading(true);
    setError('');

    return context.with(trace.setSpan(context.active(), span), async () => {
      try {
        span.addEvent('product.update.start');
        await ProductAPI.updateProduct(userId, formData.id, formData);
        
        span.addEvent('product.updated', { productId: formData.id });
        span.setStatus({ code: SpanStatusCode.OK });
        
        setEditingProduct(null);
        resetForm();
        await loadProducts();
      } catch (err) {
        setError(`Failed to update product: ${err.message}`);
        span.recordException(err);
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: err.message
        });
      } finally {
        setLoading(false);
        span.end();
      }
    });
  };

  /**
   * Delete a product
   * WRITE operation for user profiling
   */
  const handleDeleteProduct = async (productId) => {
    const span = tracer.startSpan('product.delete', {
      attributes: {
        'user.id': userId,
        'product.id': productId,
        'action': 'delete_product',
        'operation.type': 'write',
      }
    });

    if (!confirm(`Delete product ${productId}?`)) {
      span.addEvent('delete.cancelled');
      span.setStatus({ code: SpanStatusCode.OK });
      span.end();
      return;
    }

    setLoading(true);
    setError('');

    return context.with(trace.setSpan(context.active(), span), async () => {
      try {
        span.addEvent('product.deletion.start');
        await ProductAPI.deleteProduct(userId, productId);
        
        span.addEvent('product.deleted', { productId });
        span.setStatus({ code: SpanStatusCode.OK });
        
        await loadProducts();
      } catch (err) {
        setError(`Failed to delete product: ${err.message}`);
        span.recordException(err);
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: err.message
        });
      } finally {
        setLoading(false);
        span.end();
      }
    });
  };

  /**
   * Search for expensive products
   * Special READ operation for profiling users interested in expensive items
   */
  const searchExpensiveProducts = async (minPrice = 100) => {
    const span = tracer.startSpan('search.expensive_products', {
      attributes: {
        'user.id': userId,
        'search.min_price': minPrice,
        'action': 'search_expensive',
        'operation.type': 'read',
        'search.type': 'expensive_filter'
      }
    });

    setLoading(true);
    setError('');

    return context.with(trace.setSpan(context.active(), span), async () => {
      try {
        const expensiveProducts = await ProductAPI.searchExpensiveProducts(userId, minPrice);
        setProducts(expensiveProducts);
        
        span.setAttribute('results.count', expensiveProducts.length);
        span.addEvent('expensive_products.found', {
          count: expensiveProducts.length,
          min_price: minPrice
        });
        span.setStatus({ code: SpanStatusCode.OK });
      } catch (err) {
        setError(`Failed to search: ${err.message}`);
        span.recordException(err);
        span.setStatus({
          code: SpanStatusCode.ERROR,
          message: err.message
        });
      } finally {
        setLoading(false);
        span.end();
      }
    });
  };

  const startEdit = (product) => {
    setEditingProduct(product);
    setFormData(product);
    setShowAddForm(false);
  };

  const resetForm = () => {
    setFormData({ id: '', name: '', price: '', expirationDate: '' });
  };

  // Login Screen
  if (!isLoggedIn) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
        <div className="bg-white rounded-lg shadow-xl p-8 w-full max-w-md">
          <div className="flex items-center justify-center mb-6">
            <User className="w-12 h-12 text-indigo-600" />
          </div>
          <h1 className="text-3xl font-bold text-center mb-6 text-gray-800">
            Product Management System
          </h1>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                User ID
              </label>
              <input
                type="text"
                value={userId}
                onChange={(e) => setUserId(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleLogin()}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                placeholder="Enter your user ID"
              />
            </div>
            {error && (
              <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg text-sm">
                {error}
              </div>
            )}
            <button
              onClick={handleLogin}
              className="w-full bg-indigo-600 text-white py-2 px-4 rounded-lg hover:bg-indigo-700 transition-colors font-medium"
            >
              Login
            </button>
          </div>
          <div className="mt-6 text-center">
            <p className="text-xs text-gray-500">
              ✨ OpenTelemetry Instrumented
            </p>
            <p className="text-xs text-gray-500 mt-1">
              Traces sent to Jaeger at localhost:4318
            </p>
          </div>
        </div>
      </div>
    );
  }

  // Main Application Screen
  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 p-6">
      <div className="max-w-6xl mx-auto">
        {/* Header */}
        <div className="bg-white rounded-lg shadow-lg p-6 mb-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-800">Product Management</h1>
              <p className="text-gray-600 mt-1">
                User: <span className="font-medium text-indigo-600">{userId}</span>
                <span className="ml-4 text-sm text-gray-500">
                  📊 All actions are traced to Jaeger
                </span>
              </p>
            </div>
            <button
              onClick={handleLogout}
              data-testid="btn-logout"
              className="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 transition-colors flex items-center gap-2"
            >
              <LogOut size={20} />
              Logout
            </button>
          </div>
        </div>

        {/* Action Bar */}
        <div className="flex flex-wrap gap-3">
          {/* Existing search by ID */}
          <input
            type="text"
            value={searchId}
            onChange={(e) => setSearchId(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
            placeholder="Search by Product ID"
            data-testid="search-product-id"
            className="flex-1 min-w-[200px] px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500"
          />
          <button
            onClick={handleSearch}
            data-testid="btn-search"
            className="px-6 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors flex items-center gap-2"
          >
            <Search size={20} />
            Search
          </button>
          <button
            onClick={loadProducts}
            data-testid="btn-display-products"
            className="px-6 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 transition-colors flex items-center gap-2"
          >
            <Eye size={20} />
            All
          </button>

          {/* New input for min price */}
          <input
            type="number"
            value={minExpensivePrice}
            onChange={(e) => setMinExpensivePrice(Number(e.target.value))}
            placeholder="Min price"
            data-testid="price-filter"
            className="w-32 px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-yellow-500"
          />
          <button
            onClick={() => searchExpensiveProducts(minExpensivePrice)}
            data-testid="btn-filter"
            className="px-6 py-2 bg-yellow-600 text-white rounded-lg hover:bg-yellow-700 transition-colors"
          >
            💰 Expensive
          </button>

          {/* Add product */}
          <button
            onClick={() => {
              setShowAddForm(true);
              setEditingProduct(null);
              resetForm();
            }}
            data-testid="btn-add-product"
            className="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors flex items-center gap-2"
          >
            <Plus size={20} />
            Add
          </button>
        </div>

        {/* Error Display */}
        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-6 py-4 rounded-lg mb-6">
            {error}
          </div>
        )}

        {/* Add/Edit Form */}
        {(showAddForm || editingProduct) && (
          <div className="bg-white rounded-lg shadow-lg p-6 mb-6">
            <h2 className="text-xl font-bold text-gray-800 mb-4">
              {editingProduct ? 'Edit Product' : 'Add New Product'}
            </h2>
            <div className="grid grid-cols-2 gap-4 mb-4">
              <input
                type="text"
                value={formData.id}
                onChange={(e) => setFormData({ ...formData, id: e.target.value })}
                disabled={!!editingProduct}
                placeholder="Product ID"
                data-testid="form-input-id"
                className="px-4 py-2 border rounded-lg"
                required
              />
              <input
                type="text"
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                placeholder="Product Name"
                data-testid="form-input-name"
                className="px-4 py-2 border rounded-lg"
                required
              />
              <input
                type="number"
                step="0.01"
                value={formData.price}
                onChange={(e) => setFormData({ ...formData, price: e.target.value })}
                placeholder="Price"
                data-testid="form-input-price"
                className="px-4 py-2 border rounded-lg"
                required
              />
              <input
                type="date"
                value={formData.expirationDate}
                onChange={(e) => setFormData({ ...formData, expirationDate: e.target.value })}
                data-testid="form-input-date"
                className="px-4 py-2 border rounded-lg"
                required
              />
            </div>
            <div className="flex gap-3">
              <button
                onClick={editingProduct ? handleUpdateProduct : handleAddProduct}
                disabled={loading}
                data-testid="btn-form-submit"
                className="px-6 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 disabled:opacity-50"
              >
                {editingProduct ? 'Update' : 'Add'}
              </button>
              <button
                onClick={() => {
                  setShowAddForm(false);
                  setEditingProduct(null);
                  resetForm();
                }}
                data-testid="btn-form-cancel"
                className="px-6 py-2 bg-gray-300 text-gray-700 rounded-lg hover:bg-gray-400"
              >
                Cancel
              </button>
            </div>
          </div>
        )}

        {/* Products Table */}
        <div className="bg-white rounded-lg shadow-lg p-6">
          <h2 className="text-xl font-bold text-gray-800 mb-4">Products</h2>
          {loading ? (
            <div className="text-center py-8 text-gray-500">Loading...</div>
          ) : products.length === 0 ? (
            <div className="text-center py-8 text-gray-500">No products found</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">ID</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Name</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Price</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Expiration</th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Actions</th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {products.map((product) => (
                    <tr key={product.id} className="hover:bg-gray-50" data-testid={`product-row-${product.id}`}>
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{product.id}</td>
                      <td data-testid="col-name" className="px-6 py-4 text-sm text-gray-500">{product.name}</td>
                      <td data-testid="col-price" className="px-6 py-4 text-sm text-gray-500">${product.price}</td>
                      <td data-testid="col-expiration" className="px-6 py-4 text-sm text-gray-500">{product.expirationDate}</td>
                      <td className="px-6 py-4 text-sm">
                        <div className="flex gap-2">
                          <button onClick={() => startEdit(product)} className="text-indigo-600 hover:text-indigo-900" data-testid="btn-edit">
                            <Edit2 size={18} />
                          </button>
                          <button onClick={() => handleDeleteProduct(product.id)} className="text-red-600 hover:text-red-900" data-testid="btn-delete">
                            <Trash2 size={18} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}