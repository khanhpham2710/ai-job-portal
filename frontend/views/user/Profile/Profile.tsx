"use client";

import type { TUser } from "@/entities/user";

import React from "react";

import { sleep } from "@/lib/utils";

import ActivityCard from "./ActivityCard";
import ProfileHeroCard from "./ProfileHeroCard";
import Personalnformation from "./Personalnformation";
import AccountSecurityCard from "./AccountSecurityCard";

const Profile = () => {
  const [editing, setEditing] = React.useState(false);
  const [uploading, setUploading] = React.useState(false);
  const user: TUser = {
    fullName: "John Doe",
    profileImage: "https://i.pravatar.cc/150?img=12",
    email: "john.doe@example.com",
    role: ["ROLE_EMPLOYER"],
    createdAt: "2025-01-15T08:30:00Z",
    lastLogin: "2027-01-02T09:15:00Z",
    status: "active",
    phone: "",
    id: "",
  };

  const [form, setForm] = React.useState(user);

  const handleSave = () => {};

  const handleAvatarUpload = async (file: File) => {
    setUploading(true);

    if (file) {
      await sleep(2000);
    }

    setUploading(false);
  };
  return (
    <div className="grid place-items-center">
      <div className="max-w-4xl min-w-4xl sm:px-4 px-8 py-8 space-y-6">
        <ProfileHeroCard
          user={user}
          editing={editing}
          uploading={uploading}
          onEdit={() => setEditing(true)}
          onCancel={() => setEditing(false)}
          onFileSelect={handleAvatarUpload}
          onSave={handleSave}
        />
        <Personalnformation
          user={user}
          editing={editing}
          form={form}
          onFormChange={(patch) => setForm((f) => ({ ...f, ...patch }))}
        />
        <AccountSecurityCard user={user} />
        <ActivityCard user={user} />
      </div>
    </div>
  );
};

export default Profile;
