import { useEffect, useState, type ChangeEvent, type FormEvent } from "react";
import { isAxiosError } from "axios";
import { toast } from "react-toastify";
import { Link } from "react-router-dom";

import userService from "../../services/userService";
import { API_ORIGIN } from "../../services/api";
import type { UserProfile } from "../../types/user";import { useAuth } from "../../context/AuthContext";

const DEFAULT_PROFILE_IMAGE = "/default-profile.svg";
const MAX_IMAGE_SIZE = 5 * 1024 * 1024;
const ALLOWED_IMAGE_TYPES = ["image/jpeg", "image/png", "image/gif", "image/webp"];

function getProfileImageUrl(path: string | null): string {
  if (!path) return DEFAULT_PROFILE_IMAGE;
  if (/^https?:\/\//i.test(path)) return path;
  return `${API_ORIGIN}${path.startsWith("/") ? path : `/${path}`}`;
}

function getErrorMessage(error: unknown, fallback: string): string {
  if (!isAxiosError(error)) return fallback;
  const data = error.response?.data as { message?: string; error?: string } | string | undefined;
  if (typeof data === "string" && data.trim()) return data;
  if (data && typeof data === "object" && data.message) return data.message;
  return fallback;
}

export default function EditProfile() {  const { refreshUser } = useAuth();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [fullname, setFullname] = useState("");
  const [profileImage, setProfileImage] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    let active = true;
    const loadProfile = async () => {
      try {
        const data = await userService.getMyProfile();
        if (!active) return;
        setProfile(data);
        setFullname(data.fullname ?? "");
      } catch (error) {
        if (active) toast.error(getErrorMessage(error, "Unable to load your profile."));
      } finally {
        if (active) setLoading(false);
      }
    };
    void loadProfile();
    return () => { active = false; };
  }, []);

  useEffect(() => {
    if (!profileImage) {
      setPreviewUrl(null);
      return;
    }
    const url = URL.createObjectURL(profileImage);
    setPreviewUrl(url);
    return () => URL.revokeObjectURL(url);
  }, [profileImage]);

  const handleImageChange = (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0] ?? null;
    if (!file) {
      setProfileImage(null);
      return;
    }
    if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
      toast.error("Choose a JPG, PNG, GIF, or WebP image.");
      event.target.value = "";
      setProfileImage(null);
      return;
    }
    if (file.size > MAX_IMAGE_SIZE) {
      toast.error("Profile images must be 5 MB or smaller.");
      event.target.value = "";
      setProfileImage(null);
      return;
    }
    setProfileImage(file);
  };

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const cleanName = fullname.trim();
    if (!cleanName) {
      toast.error("Full name is required.");
      return;
    }
    if (cleanName.length > 50) {
      toast.error("Full name must not exceed 50 characters.");
      return;
    }

    const formData = new FormData();
    formData.append("fullname", cleanName);
    if (profileImage) formData.append("profileImage", profileImage, profileImage.name);

    try {
      setSaving(true);
      const updatedProfile = await userService.updateMyProfile(formData);
      setProfile(updatedProfile);      await refreshUser();
      setFullname(updatedProfile.fullname);
      setProfileImage(null);
      toast.success("Profile updated successfully.");
    } catch (error) {
      toast.error(getErrorMessage(error, "Unable to update your profile."));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <div className="page-loading">Loading your profile...</div>;

  if (!profile) {
    return (
      <section className="profile-page">
        <div className="empty-state">
          <i className="bi bi-person-exclamation" />
          <h2>Profile unavailable</h2>
          <p>We couldn't load your account details. Please refresh and try again.</p>
          <button className="btn btn-primary" onClick={() => window.location.reload()}>Retry</button>
        </div>
      </section>
    );
  }

  return (
    <section className="profile-page">
      <div className="page-heading">
        <div>
          <h1 className="page-title">Edit Profile</h1>
          <p className="page-subtitle">Manage your personal information and profile photo.</p>
        </div>
        <Link to="/home" className="btn btn-outline-secondary">Back to dashboard</Link>
      </div>

      <div className="card profile-card">
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <div className="profile-photo-section">
              <img
                src={previewUrl ?? getProfileImageUrl(profile.profileImgPath)}
                onError={(event) => { event.currentTarget.onerror = null; event.currentTarget.src = DEFAULT_PROFILE_IMAGE; }}
                alt="Your profile"
                className="profile-photo-preview"
              />
              <div className="profile-photo-copy">
                <h2>Profile photo</h2>
                <p>Choose a clear image. JPG, PNG, GIF, or WebP; maximum 5 MB.</p>
                <label className="btn btn-outline-primary btn-sm" htmlFor="profileImage">Choose image</label>
                <input id="profileImage" type="file" className="visually-hidden" accept=".jpg,.jpeg,.png,.gif,.webp,image/jpeg,image/png,image/gif,image/webp" onChange={handleImageChange} />
                {profileImage && <button type="button" className="btn btn-link btn-sm ms-2" onClick={() => setProfileImage(null)}>Remove selection</button>}
                {profileImage && <div className="profile-file-name">Selected: {profileImage.name}</div>}
              </div>
            </div>

            <hr className="my-4" />

            <div className="row g-3">
              <div className="col-12">
                <label className="form-label" htmlFor="profileEmail">Email address</label>
                <input id="profileEmail" type="email" className="form-control" value={profile.email} disabled readOnly />
                <div className="form-text">Your email address cannot be changed here.</div>
              </div>
              <div className="col-12">
                <label className="form-label" htmlFor="fullname">Full name</label>
                <input id="fullname" type="text" className="form-control" value={fullname} onChange={(event) => setFullname(event.target.value)} maxLength={50} autoComplete="name" required />
                <div className="form-text">Up to 50 characters.</div>
              </div>
            </div>

            <div className="d-flex justify-content-end gap-2 mt-4">
              <button type="button" className="btn btn-outline-secondary" onClick={() => { setFullname(profile.fullname); setProfileImage(null); }}>Discard changes</button>
              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? <><span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />Saving...</> : "Save changes"}
              </button>
            </div>
          </form>
        </div>
      </div>
    </section>
  );
}
