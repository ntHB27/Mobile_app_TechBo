// Temporary: PR 20 replaces this file with the real profile tab
import AsyncStorage from "@react-native-async-storage/async-storage";
import { router, type Href } from "expo-router";
import { Button, ScrollView } from "react-native";

const LINKS: [string, string][] = [
  ["Edit profile", "/profile/edit"],
  ["Change password", "/profile/change-password"],
  ["My venues (owner)", "/owner/my-venues"],
];

export default function ProfileStub() {
  return (
    <ScrollView contentContainerStyle={{ padding: 24, paddingTop: 64, gap: 12 }}>
      {LINKS.map(([label, href]) => (
        <Button key={label} title={label} onPress={() => router.push(href as Href)} />
      ))}
      <Button
        title="Log out"
        color="red"
        onPress={async () => {
          await AsyncStorage.multiRemove(["accessToken", "userRole", "userId", "role", "user"]);
          router.replace("/login");
        }}
      />
    </ScrollView>
  );
}
