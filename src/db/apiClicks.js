import { UAParser } from "ua-parser-js";
import supabase from "./supabase";
import { API_BASE } from "./config";

// export async function getClicks() {
//   let {data, error} = await supabase.from("clicks").select("*");

//   if (error) {
//     console.error(error);
//     throw new Error("Unable to load Stats");
//   }

//   return data;
// }

export async function getClicksForUrls(urlIds) {
  if (!API_BASE) {
    const { data, error } = await supabase
      .from("clicks")
      .select("*")
      .in("url_id", urlIds);
    if (error) return null;
    return data;
  }
  const params = new URLSearchParams();
  urlIds.forEach((id) => params.append("urlIds", id));
  const res = await fetch(`${API_BASE}/api/clicks?${params.toString()}`);
  if (!res.ok) {
    console.error("Error fetching clicks:", await res.text());
    return null;
  }
  const data = await res.json();
  return data.map((c) => ({
    id: c.id,
    url_id: c.url?.id,
    city: c.city,
    country: c.country,
    device: c.device,
    created_at: c.createdAt,
  }));
}

export async function getClicksForUrl(url_id) {
  if (!API_BASE) {
    const { data, error } = await supabase
      .from("clicks")
      .select("*")
      .eq("url_id", url_id);
    if (error) throw new Error("Unable to load Stats");
    return data;
  }
  const res = await fetch(`${API_BASE}/api/clicks/${url_id}`);
  if (!res.ok) throw new Error("Unable to load Stats");
  const data = await res.json();
  return data.map((c) => ({
    id: c.id,
    url_id: c.url?.id,
    city: c.city,
    country: c.country,
    device: c.device,
    created_at: c.createdAt,
  }));
}

const parser = new UAParser();

export const storeClicks = async ({ id, originalUrl }) => {
  try {
    if (!API_BASE) {
      const res = parser.getResult();
      const device = res.type || "desktop";
      const response = await fetch("https://ipapi.co/json");
      const { city, country_name: country } = await response.json();
      await supabase.from("clicks").insert({
        url_id: id,
        city: city,
        country: country,
        device: device,
      });
      window.location.href = originalUrl;
      return;
    }

    // Spring backend path
    const redirect = await fetch(`${API_BASE}/api/urls/resolve/${encodeURIComponent(id)}`);
    if (redirect.ok) {
      window.location.href = `${API_BASE}/${encodeURIComponent(id)}`;
      return;
    }
    window.location.href = originalUrl;
  } catch (error) {
    console.error("Error recording click:", error);
    window.location.href = originalUrl;
  }
};
