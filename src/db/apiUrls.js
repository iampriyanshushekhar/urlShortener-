import supabase, { supabaseUrl } from "./supabase";
import { API_BASE } from "./config";

function adaptUrl(u) {
  if (!u) return u;
  return {
    id: u.id,
    user_id: u.userId,
    title: u.title,
    original_url: u.originalUrl,
    custom_url: u.customUrl,
    short_url: u.shortUrl,
    qr: u.qr,
  };
}

export async function getUrls(user_id) {
  if (!API_BASE) {
    const { data, error } = await supabase
      .from("urls")
      .select("*")
      .eq("user_id", user_id);
    if (error) throw new Error("Unable to load URLs");
    return data;
  }
  const res = await fetch(`${API_BASE}/api/urls?user_id=${encodeURIComponent(user_id)}`);
  if (!res.ok) throw new Error("Unable to load URLs");
  const data = await res.json();
  return data.map(adaptUrl);
}

export async function getUrl({ id, user_id }) {
  if (!API_BASE) {
    const { data, error } = await supabase
      .from("urls")
      .select("*")
      .eq("id", id)
      .eq("user_id", user_id)
      .single();
    if (error) throw new Error("Short Url not found");
    return data;
  }
  const res = await fetch(`${API_BASE}/api/urls/${id}?user_id=${encodeURIComponent(user_id)}`);
  if (res.status === 404) throw new Error("Short Url not found");
  if (!res.ok) throw new Error("Unable to load URL");
  const data = await res.json();
  return adaptUrl(data);
}

export async function getLongUrl(id) {
  if (!API_BASE) {
    const { data: shortLinkData, error: shortLinkError } = await supabase
      .from("urls")
      .select("id, original_url")
      .or(`short_url.eq.${id},custom_url.eq.${id}`)
      .single();
    if (shortLinkError && shortLinkError.code !== "PGRST116") return null;
    return shortLinkData;
  }
  const res = await fetch(`${API_BASE}/api/urls/resolve/${encodeURIComponent(id)}`);
  if (res.status === 404) return null;
  if (!res.ok) throw new Error("Error fetching short link");
  const data = await res.json();
  return { id: data.id, original_url: data.originalUrl };
}

export async function createUrl({ title, longUrl, customUrl, user_id }, qrcode) {
  const fileName = `qr-${Math.random().toString(36).slice(2, 8)}`;
  const { error: storageError } = await supabase.storage
    .from("qrs")
    .upload(fileName, qrcode);
  if (storageError) throw new Error(storageError.message);
  const qr = `${supabaseUrl}/storage/v1/object/public/qrs/${fileName}`;

  if (!API_BASE) {
    const short_url = Math.random().toString(36).substr(2, 6);
    const { data, error } = await supabase
      .from("urls")
      .insert([
        {
          title,
          user_id,
          original_url: longUrl,
          custom_url: customUrl || null,
          short_url,
          qr,
        },
      ])
      .select();
    if (error) throw new Error("Error creating short URL");
    return data;
  }

  const res = await fetch(`${API_BASE}/api/urls`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      title,
      longUrl,
      customUrl: customUrl || null,
      userId: user_id,
      qr,
    }),
  });
  if (!res.ok) throw new Error("Error creating short URL");
  const created = await res.json();
  return [adaptUrl(created)];
}

export async function deleteUrl(id) {
  if (!API_BASE) {
    const { data, error } = await supabase.from("urls").delete().eq("id", id);
    if (error) throw new Error("Unable to delete Url");
    return data;
  }
  const res = await fetch(`${API_BASE}/api/urls/${id}`, { method: "DELETE" });
  if (!res.ok) throw new Error("Unable to delete Url");
  return true;
}
