// The Profile page: coding platforms, note style and account.
import Account from '@/components/profile/Account';
import CodingPlatforms from '@/components/profile/CodingPlatforms';
import NoteStyle from '@/components/profile/NoteStyle';
import ProfileSection from '@/components/profile/ProfileSection';
import LeaveWarning from '@/components/ui/LeaveWarning';
import PageHeader from '@/components/ui/PageHeader';
import { useNoteStyle } from '@/hooks/useNoteStyle';
import { usePlatformRows } from '@/hooks/usePlatformRows';

export default function ProfilePage() {
  const platformRows = usePlatformRows();
  const noteStyle = useNoteStyle();

  return (
    <>
      <PageHeader title="Profile" description="Your coding platforms, your note style and your account." />

      <ProfileSection
        title="Coding platforms"
        text="Problems that you solve from the day you connect become notes automatically."
      >
        <CodingPlatforms platformRows={platformRows} />
      </ProfileSection>
      <ProfileSection
        title="Note style"
        text="Every new note uses these settings. On the Generate page you can change them for one note."
      >
        <NoteStyle noteStyle={noteStyle} />
      </ProfileSection>
      <ProfileSection title="Account" text="You are logged in with this account.">
        <Account />
      </ProfileSection>

      <LeaveWarning hasChanges={platformRows.hasChanges || noteStyle.hasChanges} />
    </>
  );
}
