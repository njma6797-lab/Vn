import React, { useEffect, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Compass, MessageSquare, Search, X } from 'lucide-react';
import { useApp } from '../app/AppContext';
import {
  Avatar,
  EmptyState,
  SectionHeader,
  VerificationBadge,
  sortProfilesByRole,
} from '../components/UiPrimitives';
import {
  ALL_CATEGORY_NAMES,
  ALL_SPECIALIZATIONS,
  CREATIVE_CATEGORIES,
  QUICK_ROLE_FILTERS,
} from '../config/directory';
import { startOrGetConversationDoc } from '../services/firestoreService';
import type { PublicProfile } from '../types/models';
import { DISCIPLINE_FILTERS, fuzzyMatches, matchesDiscipline } from '../utils/searchUtils';

export const DirectoryPage: React.FC = () => {
  const { handle, strings, language, profiles, user, setSelectedPeer, setActiveConversation, showToast } =
    useApp();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const isArabic = language === 'ar';

  const [query, setQuery] = useState(searchParams.get('q') ?? '');
  const [selectedDiscipline, setSelectedDiscipline] = useState<string>('All');
  const [selectedCategory, setSelectedCategory] = useState<string>('All');
  const [selectedRole, setSelectedRole] = useState<string>('');

  useEffect(() => {
    const incoming = searchParams.get('q');
    if (incoming !== null) setQuery(incoming);
  }, [searchParams]);

  const filteredRoles = useMemo(() => {
    return ALL_SPECIALIZATIONS.filter((role) => {
      if (selectedCategory !== 'All' && !CREATIVE_CATEGORIES[selectedCategory]?.includes(role)) {
        return false;
      }
      if (!matchesDiscipline(selectedDiscipline, role)) return false;
      return fuzzyMatches(query, role);
    });
  }, [query, selectedCategory, selectedDiscipline]);

  const filteredProfiles = useMemo(() => {
    const matched = profiles.filter((p) => {
      if (selectedCategory !== 'All' && p.category !== selectedCategory) return false;
      if (selectedRole && p.specialization !== selectedRole) return false;
      if (!matchesDiscipline(selectedDiscipline, p.category, p.specialization, p.headline, p.cvSummary, p.skills.join(' '))) {
        return false;
      }
      return fuzzyMatches(
        query,
        p.fullName,
        p.username,
        p.headline,
        p.cvSummary,
        p.category,
        p.specialization,
        p.country,
        p.skills.join(' '),
      );
    });
    return sortProfilesByRole(matched);
  }, [profiles, query, selectedCategory, selectedDiscipline, selectedRole]);

  const handleMessage = async (peer: PublicProfile) => {
    if (!handle || !user) return;
    try {
      const conv = await startOrGetConversationDoc(handle.db, user.uid, peer);
      setActiveConversation(conv);
      navigate('/messages');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to start conversation');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navDirectory}
        subtitle={`${filteredRoles.length} / ${ALL_SPECIALIZATIONS.length} specializations · ${filteredProfiles.length} live members`}
      />

      <div className="card stack">
        <div className="search-wrap">
          <Search size={18} />
          <input
            className="input"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={strings.searchHint}
            aria-label={strings.searchHint}
          />
          {query && (
            <button
              type="button"
              className="search-clear"
              onClick={() => setQuery('')}
              aria-label="Clear search"
            >
              <X size={16} />
            </button>
          )}
        </div>

        {/* Skill & Discipline Filtering Bar */}
        <div>
          <div className="small muted" style={{ marginBottom: 8 }}>
            {isArabic ? 'تصفية حسب المهارة والتخصص:' : 'Filter by skill & discipline:'}
          </div>
          <div className="row wrap">
            {DISCIPLINE_FILTERS.map((disc) => (
              <button
                key={disc}
                type="button"
                className={`chip${selectedDiscipline === disc ? ' active' : ''}`}
                onClick={() => {
                  setSelectedDiscipline(disc);
                  setSelectedRole('');
                }}
              >
                {disc === 'All' ? strings.all : disc}
              </button>
            ))}
          </div>
        </div>

        <div className="row wrap">
          <button
            type="button"
            className={`chip${selectedCategory === 'All' ? ' active' : ''}`}
            onClick={() => {
              setSelectedCategory('All');
              setSelectedRole('');
            }}
          >
            {strings.all}
          </button>
          {ALL_CATEGORY_NAMES.map((cat) => (
            <button
              key={cat}
              type="button"
              className={`chip${selectedCategory === cat ? ' active' : ''}`}
              onClick={() => {
                setSelectedCategory(cat);
                setSelectedRole('');
              }}
            >
              {cat}
            </button>
          ))}
        </div>

        <div>
          <div className="small muted" style={{ marginBottom: 8 }}>
            {isArabic ? 'أدوار سريعة:' : 'Quick roles:'}
          </div>
          <div className="row wrap">
            {QUICK_ROLE_FILTERS.map((role) => (
              <button
                key={role}
                type="button"
                className={`chip${selectedRole === role ? ' active' : ''}`}
                style={{ minHeight: 34, fontSize: 12 }}
                onClick={() => setSelectedRole((prev) => (prev === role ? '' : role))}
              >
                {role}
              </button>
            ))}
            {(query || selectedRole || selectedCategory !== 'All' || selectedDiscipline !== 'All') && (
              <button
                type="button"
                className="btn-outline"
                style={{ minHeight: 34 }}
                onClick={() => {
                  setQuery('');
                  setSelectedDiscipline('All');
                  setSelectedCategory('All');
                  setSelectedRole('');
                }}
              >
                {isArabic ? 'إعادة ضبط' : 'Reset filters'}
              </button>
            )}
          </div>
        </div>
      </div>

      <div className="card">
        <h2 style={{ margin: '0 0 12px', fontSize: 16, fontFamily: 'var(--vn-font-display)' }}>
          {isArabic ? `التخصصات الإبداعية (${filteredRoles.length})` : `Creative Specializations (${filteredRoles.length})`}
        </h2>
        <div className="row wrap">
          {filteredRoles.map((role) => (
            <button
              key={role}
              type="button"
              className={`tag${selectedRole === role ? ' tag-red' : ''}`}
              style={{ cursor: 'pointer', padding: '7px 12px' }}
              onClick={() => setSelectedRole((prev) => (prev === role ? '' : role))}
            >
              {role}
            </button>
          ))}
          {filteredRoles.length === 0 && <span className="muted small">No roles match “{query}”.</span>}
        </div>
      </div>

      {filteredProfiles.length === 0 ? (
        <EmptyState
          icon={<Compass size={26} />}
          title="No matching members yet"
          body={
            profiles.length === 0
              ? 'No profiles exist in Firestore yet. Sign in and complete your profile to appear in the global directory.'
              : 'Try clearing your role, discipline, or search filter.'
          }
        />
      ) : (
        <div className="grid-2">
          {filteredProfiles.map((p) => {
            const excerpt = p.cvSummary || p.headline || p.bio;
            return (
              <article key={p.id} className="card" style={{ padding: 0, overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
                <div
                  className="spotlight-banner"
                  style={
                    p.bannerDataUrl
                      ? { backgroundImage: `url("${p.bannerDataUrl}")` }
                      : undefined
                  }
                />
                <div className="stack" style={{ padding: '0 16px 16px', marginTop: -26, flex: 1 }}>
                  <div className="row-between" style={{ alignItems: 'flex-end' }}>
                    <Avatar
                      name={p.fullName}
                      src={p.avatarDataUrl}
                      level={p.verificationLevel}
                      accent={p.verificationLevel !== 'none'}
                      size={52}
                    />
                    <span className="tag">{p.availability.replace(/_/g, ' ')}</span>
                  </div>

                  <div>
                    <div className="row" style={{ gap: 6, flexWrap: 'wrap' }}>
                      <strong>{p.fullName}</strong>
                      <VerificationBadge level={p.verificationLevel} />
                    </div>
                    <div className="small muted">@{p.username} · {p.country}</div>
                  </div>

                  <div>
                    <div style={{ fontWeight: 600, fontSize: 14 }}>{p.specialization}</div>
                    {excerpt && (
                      <p
                        className="small muted"
                        style={{
                          margin: '4px 0 0',
                          lineHeight: 1.45,
                          display: '-webkit-box',
                          WebkitLineClamp: 2,
                          WebkitBoxOrient: 'vertical',
                          overflow: 'hidden',
                        }}
                      >
                        {excerpt}
                      </p>
                    )}
                  </div>

                  {p.skills.length > 0 && (
                    <div className="row wrap">
                      {p.skills.slice(0, 6).map((s) => (
                        <span key={s} className="tag">
                          {s}
                        </span>
                      ))}
                    </div>
                  )}

                  <div className="row" style={{ marginTop: 'auto' }}>
                    <button
                      type="button"
                      className="btn-outline"
                      onClick={() => {
                        setSelectedPeer(p);
                        navigate('/profile');
                      }}
                    >
                      {strings.viewProfile}
                    </button>
                    {user && p.userId !== user.uid && (
                      <button type="button" className="btn-primary" onClick={() => void handleMessage(p)}>
                        <MessageSquare size={15} /> Message
                      </button>
                    )}
                  </div>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
};
