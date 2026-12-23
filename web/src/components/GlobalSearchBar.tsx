import React, { useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FolderKanban, Hash, Search, User, X } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { ALL_SPECIALIZATIONS } from '../config/directory';
import { fuzzyMatches } from '../utils/searchUtils';
import { Avatar, VerificationBadge } from './UiPrimitives';

export const GlobalSearchBar: React.FC = () => {
  const { profiles, projects, language, setSelectedPeer } = useApp();
  const navigate = useNavigate();
  const isArabic = language === 'ar';

  const [query, setQuery] = useState('');
  const [open, setOpen] = useState(false);
  const blurTimer = useRef<number | null>(null);

  const results = useMemo(() => {
    const q = query.trim();
    if (!q) return { members: [], tags: [], projects: [] };

    const members = profiles
      .filter((p) =>
        fuzzyMatches(
          q,
          p.fullName,
          p.username,
          p.specialization,
          p.category,
          p.headline,
          p.cvSummary,
          p.country,
          p.skills.join(' '),
        ),
      )
      .slice(0, 4);

    const dynamicTags = new Set<string>(ALL_SPECIALIZATIONS);
    for (const p of profiles) {
      for (const s of p.skills) dynamicTags.add(s);
    }
    for (const proj of projects) {
      for (const s of proj.skills) dynamicTags.add(s);
    }
    const tags = Array.from(dynamicTags)
      .filter((t) => fuzzyMatches(q, t))
      .slice(0, 6);

    const matchedProjects = projects
      .filter((proj) =>
        fuzzyMatches(q, proj.title, proj.category, proj.description, proj.ownerName, proj.skills.join(' '), proj.tools.join(' ')),
      )
      .slice(0, 4);

    return { members, tags, projects: matchedProjects };
  }, [profiles, projects, query]);

  const totalResults = results.members.length + results.tags.length + results.projects.length;

  const submitSearch = (value: string) => {
    setOpen(false);
    const trimmed = value.trim();
    navigate(trimmed ? `/directory?q=${encodeURIComponent(trimmed)}` : '/directory');
  };

  return (
    <div
      className="global-search"
      onFocus={() => {
        if (blurTimer.current) window.clearTimeout(blurTimer.current);
        setOpen(true);
      }}
      onBlur={() => {
        blurTimer.current = window.setTimeout(() => setOpen(false), 180);
      }}
    >
      <form
        className="global-search-form"
        onSubmit={(e) => {
          e.preventDefault();
          submitSearch(query);
        }}
      >
        <Search size={16} className="global-search-icon" aria-hidden="true" />
        <input
          type="search"
          className="global-search-input"
          value={query}
          onChange={(e) => {
            setQuery(e.target.value);
            setOpen(true);
          }}
          placeholder={
            isArabic
              ? 'ابحث عن مبدعين، تخصصات، أو مشاريع...'
              : 'Search talent, tags, agency projects...'
          }
          aria-label={isArabic ? 'بحث شامل' : 'Global search'}
        />
        {query && (
          <button
            type="button"
            className="global-search-clear"
            onClick={() => setQuery('')}
            aria-label={isArabic ? 'مسح البحث' : 'Clear search'}
          >
            <X size={14} />
          </button>
        )}
      </form>

      {open && query.trim().length > 0 && (
        <div className="global-search-dropdown" role="listbox" aria-label="Search results">
          {totalResults === 0 ? (
            <div className="global-search-empty">
              {isArabic
                ? `لا توجد نتائج مطابقة لـ "${query}". اضغط Enter للبحث في الدليل.`
                : `No instant matches for "${query}". Press Enter to search directory.`}
            </div>
          ) : (
            <>
              {results.members.length > 0 && (
                <div className="global-search-group">
                  <div className="global-search-heading">
                    <User size={13} />
                    <span>{isArabic ? 'المبدعون' : 'Creative Professionals'}</span>
                  </div>
                  {results.members.map((m) => (
                    <button
                      key={m.id}
                      type="button"
                      className="global-search-item"
                      onMouseDown={(e) => e.preventDefault()}
                      onClick={() => {
                        setOpen(false);
                        setSelectedPeer(m);
                        navigate('/profile');
                      }}
                    >
                      <Avatar name={m.fullName} src={m.avatarDataUrl} level={m.verificationLevel} size={30} />
                      <div style={{ minWidth: 0, flex: 1, textAlign: 'start' }}>
                        <div className="row" style={{ gap: 6 }}>
                          <strong style={{ fontSize: 13 }}>{m.fullName}</strong>
                          <VerificationBadge level={m.verificationLevel} />
                        </div>
                        <div className="small muted">{m.specialization}</div>
                      </div>
                    </button>
                  ))}
                </div>
              )}

              {results.tags.length > 0 && (
                <div className="global-search-group">
                  <div className="global-search-heading">
                    <Hash size={13} />
                    <span>{isArabic ? 'التخصصات والوسوم' : 'Tags & Disciplines'}</span>
                  </div>
                  <div className="row wrap" style={{ padding: '4px 8px 6px', gap: 6 }}>
                    {results.tags.map((tag) => (
                      <button
                        key={tag}
                        type="button"
                        className="tag tag-red"
                        style={{ cursor: 'pointer' }}
                        onMouseDown={(e) => e.preventDefault()}
                        onClick={() => {
                          setQuery(tag);
                          submitSearch(tag);
                        }}
                      >
                        {tag}
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {results.projects.length > 0 && (
                <div className="global-search-group">
                  <div className="global-search-heading">
                    <FolderKanban size={13} />
                    <span>{isArabic ? 'مشاريع الوكالة' : 'Agency Projects'}</span>
                  </div>
                  {results.projects.map((proj) => (
                    <button
                      key={proj.id}
                      type="button"
                      className="global-search-item"
                      onMouseDown={(e) => e.preventDefault()}
                      onClick={() => {
                        setOpen(false);
                        navigate(`/portfolio?q=${encodeURIComponent(proj.title)}`);
                      }}
                    >
                      <FolderKanban size={18} color="#ff3b1f" />
                      <div style={{ minWidth: 0, flex: 1, textAlign: 'start' }}>
                        <strong style={{ fontSize: 13 }}>{proj.title}</strong>
                        <div className="small muted">{proj.category} · {proj.ownerName}</div>
                      </div>
                    </button>
                  ))}
                </div>
              )}
            </>
          )}
        </div>
      )}
    </div>
  );
};
