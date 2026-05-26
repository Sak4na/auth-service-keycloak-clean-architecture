"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { Box, CircularProgress, Alert, Button } from "@mui/material";
import { CookiesAdapterImpl, CookiesKey } from "../../src/adapters/cookies.adapter";
import { useAuthStore } from "../../src/stores/auth.store";
import { extractUserClaims } from "../../src/utils/jwt.decoder";

export default function CallbackPage() {
  const router = useRouter();
  const authStore = useAuthStore();
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    async function handleCallback() {
      try {
        const params = new URLSearchParams(window.location.search);
        const code = params.get("code");
        const redirect_uri = params.get("redirect_uri") || params.get("redirectUri") || `${window.location.origin}/callback`;

        if (!code) {
          setError("Missing authorization code in callback URL.");
          setIsLoading(false);
          return;
        }

        const base = process.env.NEXT_PUBLIC_API_BASE_URL || "";
        const url = `${base}/api/auth/google/callback?code=${encodeURIComponent(code)}&redirect_uri=${encodeURIComponent(redirect_uri)}`;

        const res = await fetch(url, { method: "GET", credentials: "include" });
        if (!res.ok) {
          const txt = await res.text();
          throw new Error(txt || `Callback failed with status ${res.status}`);
        }

        const body = await res.json();
        const tokenData = body?.data;
        if (!tokenData || !tokenData.accessToken) {
          throw new Error(body?.message || "Invalid token response from server");
        }

        // Persist refresh and id tokens in cookies
        const cookies = new CookiesAdapterImpl();
        if (tokenData.refreshToken) {
          cookies.set(CookiesKey.RefreshToken, tokenData.refreshToken, {
            maxAge: 7 * 24 * 60 * 60,
            path: "/",
            secure: window.location.protocol === "https:",
            sameSite: "Lax",
          });
        }
        if (tokenData.idToken) {
          cookies.set(CookiesKey.IdToken, tokenData.idToken, {
            maxAge: tokenData.expiresIn || 300,
            path: "/",
            secure: window.location.protocol === "https:",
            sameSite: "Lax",
          });
        }

        // Store access token in auth store (and sessionStorage via store)
        authStore.setAccessToken(tokenData.accessToken);

        // Decode token to get user info and set user
        const claims = extractUserClaims(tokenData.accessToken);
        if (claims) {
          authStore.setUser({
            id: claims.sub || "",
            email: claims.email,
            name: claims.name,
            given_name: claims.given_name,
            family_name: claims.family_name,
            preferred_username: claims.preferred_username,
            email_verified: claims.email_verified,
          });
        }

        // Redirect to dashboard
        router.replace("/dashboard");
      } catch (err: any) {
        setError(err?.message || String(err));
      } finally {
        setIsLoading(false);
      }
    }

    handleCallback();
  }, [authStore, router]);

  if (isLoading)
    return (
      <main className="min-h-screen flex items-center justify-center bg-slate-50">
        <Box sx={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 2 }}>
          <CircularProgress />
          <p className="text-slate-600">Processing sign-in callback...</p>
        </Box>
      </main>
    );

  return (
    <main className="min-h-screen flex items-center justify-center bg-slate-50 p-6">
      <div style={{ maxWidth: 720, width: "100%" }}>
        {error ? (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        ) : (
          <Alert severity="success" sx={{ mb: 2 }}>
            Sign-in successful — redirecting to dashboard.
          </Alert>
        )}
        <Box sx={{ display: "flex", gap: 2, mt: 2 }}>
          <Button variant="contained" onClick={() => router.push("/login")}>Back to login</Button>
          <Button variant="outlined" onClick={() => router.push("/dashboard")}>Go to dashboard</Button>
        </Box>
      </div>
    </main>
  );
}
