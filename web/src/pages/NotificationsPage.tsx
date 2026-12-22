import React, { useState } from 'react';
import { Bell, BellRing, Check } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, SectionHeader } from '../components/UiPrimitives';
import { markNotificationReadDoc } from '../services/firestoreService';
import {
  getNotificationPermission,
  requestBrowserNotificationPermission,
  showBrowserNotification,
} from '../services/notifications';

export const NotificationsPage: React.FC = () => {
  const { handle, strings, language, notifications, showToast } = useApp();
  const [perm, setPerm] = useState(getNotificationPermission());

  const handleEnableNotifications = async () => {
    const next = await requestBrowserNotificationPermission();
    setPerm(next);
    if (next === 'granted') {
      await showBrowserNotification(
        'VN DIGITAL',
        language === 'ar'
          ? 'تم تفعيل إشعارات المتصفح بنجاح.'
          : 'Browser notifications are now active.',
      );
      showToast('Notifications enabled');
    } else if (next === 'unsupported') {
      showToast('Browser does not support web notifications.');
    } else {
      showToast(`Permission status: ${next}`);
    }
  };

  const markRead = async (id: string) => {
    if (!handle) return;
    try {
      await markNotificationReadDoc(handle.db, id);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to mark notification read');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navNotifications}
        subtitle={`${notifications.filter((n) => !n.read).length} unread`}
        action={
          <button
            type="button"
            className="btn-outline"
            onClick={() => void handleEnableNotifications()}
          >
            <BellRing size={16} />
            {perm === 'granted' ? 'Send Test Alert' : 'Enable Alerts'}
          </button>
        }
      />

      {notifications.length === 0 ? (
        <EmptyState
          icon={<Bell size={26} />}
          title="No notifications yet"
          body="Account and activity notifications saved in Firestore will appear here in real time."
        />
      ) : (
        <div className="stack">
          {notifications.map((n) => (
            <div key={n.id} className={`card row-between${n.read ? '' : ' card-accent'}`}>
              <div>
                <div style={{ fontWeight: 700 }}>{n.title}</div>
                <div className="small muted" style={{ marginTop: 4 }}>
                  {n.body}
                </div>
              </div>
              {!n.read && (
                <button
                  type="button"
                  className="btn-outline"
                  onClick={() => void markRead(n.id)}
                >
                  <Check size={15} /> Read
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
