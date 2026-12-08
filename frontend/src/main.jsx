import React from "react";
import { createRoot } from "react-dom/client";
import { AuthProvider, useAuth } from "react-oidc-context";
import App from "./App.jsx";
import "./styles.css";

const issuer = import.meta.env.VITE_OIDC_AUTHORITY;
const clientId = import.meta.env.VITE_OIDC_CLIENT_ID;
const disabledAuth = {
  isAuthenticated: false, isLoading: false, user: null,
  signinRedirect: async () => { throw new Error("Set VITE_OIDC_AUTHORITY and VITE_OIDC_CLIENT_ID to enable sign-in."); },
  signoutRedirect: async () => {},
};

function ConnectedApp() {
  const auth = useAuth();
  return <App auth={auth} />;
}
const root = createRoot(document.getElementById("root"));
root.render(
  <React.StrictMode>
    {issuer && clientId ? (
      <AuthProvider
        authority={issuer}
        client_id={clientId}
        redirect_uri={window.location.origin + "/"}
        post_logout_redirect_uri={window.location.origin + "/"}
        response_type="code"
        scope={import.meta.env.VITE_OIDC_SCOPE || "openid profile email"}
        automaticSilentRenew={false}
        onSigninCallback={() => window.history.replaceState({}, document.title, window.location.pathname)}
      >
        <ConnectedApp />
      </AuthProvider>
    ) : <App auth={disabledAuth} />}
  </React.StrictMode>
);
