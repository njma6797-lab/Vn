import React, { useEffect, useState } from 'react';
import { MessageSquare, Send } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, SectionHeader } from '../components/UiPrimitives';
import { sendMessageDoc, subscribeMessages } from '../services/firestoreService';
import type { ChatMessage } from '../types/models';

export const MessagesPage: React.FC = () => {
  const {
    handle,
    strings,
    user,
    currentProfile,
    conversations,
    activeConversation,
    setActiveConversation,
    showToast,
  } = useApp();

  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [draft, setDraft] = useState('');

  useEffect(() => {
    if (!handle || !user || !activeConversation) {
      setMessages([]);
      return;
    }
    const unsub = subscribeMessages(handle.db, activeConversation.id, user.uid, setMessages, (msg) =>
      showToast(msg),
    );
    return () => unsub();
  }, [handle, user, activeConversation, showToast]);

  const handleSend = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile || !activeConversation || !draft.trim()) return;
    const text = draft;
    setDraft('');
    try {
      await sendMessageDoc(handle.db, activeConversation, currentProfile, text);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to send message');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navMessages}
        subtitle={`${conversations.length} conversations`}
      />

      {conversations.length === 0 ? (
        <EmptyState
          icon={<MessageSquare size={26} />}
          title="No conversations yet"
          body="Open Talent Discovery and select Message on any member profile to start chatting."
        />
      ) : (
        <div className="msg-layout">
          <div className="card stack" style={{ padding: 12 }}>
            {conversations.map((c) => {
              const active = activeConversation?.id === c.id;
              return (
                <button
                  key={c.id}
                  type="button"
                  onClick={() => setActiveConversation(c)}
                  className="card"
                  style={{
                    padding: 12,
                    textAlign: 'start',
                    background: active ? 'rgba(255,59,31,0.14)' : 'var(--vn-bg)',
                    borderColor: active ? 'rgba(255,59,31,0.5)' : 'var(--vn-border-subtle)',
                  }}
                >
                  <div style={{ fontWeight: 700, fontSize: 14 }}>{c.peerTitle}</div>
                  <div className="small muted" style={{ marginTop: 4 }}>
                    {c.lastMessage}
                  </div>
                </button>
              );
            })}
          </div>

          <div className="card stack" style={{ minHeight: 420 }}>
            {!activeConversation ? (
              <div style={{ margin: 'auto' }}>
                <EmptyState
                  icon={<MessageSquare size={24} />}
                  title="Select a conversation"
                  body="Choose a thread from the left to view real-time Firestore messages."
                />
              </div>
            ) : (
              <>
                <div style={{ fontWeight: 700, borderBottom: '1px solid var(--vn-border-subtle)', paddingBottom: 10 }}>
                  {activeConversation.peerTitle}
                </div>
                <div className="stack" style={{ flex: 1, overflowY: 'auto', maxHeight: 400 }}>
                  {messages.length === 0 ? (
                    <span className="muted small">No messages in this thread yet.</span>
                  ) : (
                    messages.map((m) => (
                      <div
                        key={m.id}
                        className={`msg-bubble${m.senderId === user?.uid ? ' me' : ' them'}`}
                      >
                        {m.text}
                      </div>
                    ))
                  )}
                </div>
                <form className="row" onSubmit={(e) => void handleSend(e)}>
                  <input
                    className="input"
                    value={draft}
                    onChange={(e) => setDraft(e.target.value)}
                    placeholder={strings.sendMessageHint}
                  />
                  <button type="submit" className="btn-primary" aria-label="Send message">
                    <Send size={16} />
                  </button>
                </form>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
