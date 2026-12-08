const BASE_URL = (import.meta.env.VITE_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

async function request(path, { token, method = "GET", body } = {}) {
  const headers = { Accept: "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers["Content-Type"] = "application/json";

  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method,
      headers,
      credentials: "omit",
      ...(body === undefined ? {} : { body: JSON.stringify(body) }),
    });
  } catch {
    throw new ApiError("Could not reach the API gateway. Check that the backend is running.", 0);
  }
  if (!response.ok) {
    const text = await response.text();
    throw new ApiError(
      response.status === 401 ? "Please sign in to continue." :
      response.status === 403 ? "You don't have permission to perform this action." :
      response.status === 404 ? "The requested item was not found." :
      `Request failed (${response.status}): ${text.slice(0, 120)}`,
      response.status
    );
  }
  if (response.status === 204 || response.headers.get("content-length") === "0") return null;
  const type = response.headers.get("content-type") || "";
  return type.includes("json") ? response.json() : response.text();
}

export const shopApi = {
  products: () => request("/products"),
  cart: token => request("/cart", { token }),
  addCartItem: (token, productId, quantity = 1) =>
    request("/cart", { token, method: "POST", body: { productId, quantity } }),
  removeCartItem: (token, productId) =>
    request(`/cart/items/${encodeURIComponent(productId)}`, { token, method: "DELETE" }),
  createOrder: (token) => request("/orders", { token, method: "POST" }),
  orders: (token) => request("/orders", { token }),
  profile: (token) => request("/users/me", { token }),
};
