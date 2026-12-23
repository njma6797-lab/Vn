import React, { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { FolderKanban, Plus, Search, Trash2, X } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, Modal, SectionHeader } from '../components/UiPrimitives';
import {
  ALL_CATEGORY_NAMES,
  PROJECT_IMAGE_KEYS,
  resolveImageKey,
} from '../config/directory';
import { createProjectDoc, deleteProjectDoc } from '../services/firestoreService';
import {
  fuzzyMatches,
  matchesDiscipline,
  PORTFOLIO_DISCIPLINE_FILTERS,
  type PortfolioDisciplineFilter,
} from '../utils/searchUtils';

export const PortfolioPage: React.FC = () => {
  const { handle, strings, language, projects, currentProfile, user, showToast } = useApp();
  const [searchParams] = useSearchParams();
  const isArabic = language === 'ar';

  const [filter, setFilter] = useState<PortfolioDisciplineFilter>('All');
  const [query, setQuery] = useState(searchParams.get('q') ?? '');
  const [showCreate, setShowCreate] = useState(false);

  const [title, setTitle] = useState('');
  const [category, setCategory] = useState('Motion Graphics');
  const [description, setDescription] = useState('');
  const [clientType, setClientType] = useState('');
  const [toolsText, setToolsText] = useState('');
  const [skillsText, setSkillsText] = useState('');
  const [imageKey, setImageKey] = useState('branding');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const incoming = searchParams.get('q');
    if (incoming !== null) setQuery(incoming);
  }, [searchParams]);

  const counts = useMemo(() => {
    const map: Record<string, number> = {};
    for (const f of PORTFOLIO_DISCIPLINE_FILTERS) {
      map[f] = projects.filter((p) =>
        matchesDiscipline(f, p.category, p.title, p.description, p.skills.join(' '), p.tools.join(' ')),
      ).length;
    }
    return map;
  }, [projects]);

  const filtered = useMemo(
    () =>
      projects.filter(
        (p) =>
          matchesDiscipline(filter, p.category, p.title, p.description, p.skills.join(' '), p.tools.join(' ')) &&
          fuzzyMatches(query, p.title, p.category, p.description, p.ownerName, p.skills.join(' '), p.tools.join(' ')),
      ),
    [projects, filter, query],
  );

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile || !title.trim() || !description.trim()) return;
    setSaving(true);
    try {
      await createProjectDoc(handle.db, currentProfile, {
        title,
        category,
        description,
        clientType,
        tools: toolsText
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean),
        skills: skillsText
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean),
        imageKey,
        visibility: 'public',
      });
      setTitle('');
      setDescription('');
      setClientType('');
      setToolsText('');
      setSkillsText('');
      setShowCreate(false);
      showToast('Project published to Firestore');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to create project');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (!handle) return;
    try {
      await deleteProjectDoc(handle.db, id);
      showToast('Project deleted');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to delete project');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navPortfolio}
        subtitle={`${filtered.length} published projects`}
        action={
          <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
            <Plus size={18} />
            {strings.addProject}
          </button>
        }
      />

      <div className="card stack">
        <div className="search-wrap">
          <Search size={18} />
          <input
            className="input"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={
              isArabic
                ? 'ابحث في المشاريع بالاسم أو المهارة أو الأداة...'
                : 'Search projects by title, skill, or tool...'
            }
            aria-label={isArabic ? 'بحث في المشاريع' : 'Search projects'}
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

        <div className="row wrap">
          {PORTFOLIO_DISCIPLINE_FILTERS.map((f) => (
            <button
              key={f}
              type="button"
              className={`chip${filter === f ? ' active' : ''}`}
              onClick={() => setFilter(f)}
            >
              {f === 'All' ? strings.all : f} ({counts[f] ?? 0})
            </button>
          ))}
        </div>
      </div>

      {filtered.length === 0 ? (
        <EmptyState
          icon={<FolderKanban size={26} />}
          title={strings.emptyTitle}
          body={
            projects.length === 0
              ? strings.emptyBody
              : `No projects match "${filter}"${query ? ` / "${query}"` : ''} yet.`
          }
          action={
            <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
              <Plus size={18} />
              {strings.addProject}
            </button>
          }
        />
      ) : (
        <div className="grid-3">
          {filtered.map((proj) => (
            <article key={proj.id} className="card stack" style={{ padding: 14 }}>
              <img
                src={resolveImageKey(proj.imageKey)}
                alt={proj.title}
                className="media-cover"
                loading="lazy"
              />
              <div className="row-between">
                <span className="tag tag-red">{proj.category}</span>
                {user && proj.ownerId === user.uid && (
                  <button
                    type="button"
                    className="icon-btn"
                    onClick={() => void handleDelete(proj.id)}
                    aria-label={strings.deleteLabel}
                  >
                    <Trash2 size={16} />
                  </button>
                )}
              </div>
              <div>
                <h2 style={{ margin: '0 0 4px', fontSize: 17, fontFamily: 'var(--vn-font-display)' }}>
                  {proj.title}
                </h2>
                <div className="small muted">by {proj.ownerName}</div>
                <p className="small muted" style={{ margin: '8px 0 0', lineHeight: 1.55 }}>
                  {proj.description}
                </p>
              </div>
              {proj.skills.length > 0 && (
                <div className="row wrap">
                  {proj.skills.slice(0, 4).map((s) => (
                    <span key={s} className="tag">
                      {s}
                    </span>
                  ))}
                </div>
              )}
            </article>
          ))}
        </div>
      )}

      {showCreate && (
        <Modal title={strings.addProject} onClose={() => setShowCreate(false)}>
          <form className="stack" onSubmit={(e) => void handleCreate(e)}>
            <div className="field">
              <label>Project Title</label>
              <input className="input" value={title} onChange={(e) => setTitle(e.target.value)} required />
            </div>
            <div className="field">
              <label>Discipline / Category</label>
              <select className="select" value={category} onChange={(e) => setCategory(e.target.value)}>
                <option value="Motion Graphics">Motion Graphics</option>
                <option value="UI/UX">UI/UX</option>
                <option value="Direction">Direction</option>
                <option value="Copywriting">Copywriting</option>
                <option value="Advertising">Advertising</option>
                <option value="Branding">Branding</option>
                <option value="Photography">Photography</option>
                {ALL_CATEGORY_NAMES.map((c) => (
                  <option key={c} value={c}>
                    {c}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Description</label>
              <textarea
                className="textarea"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label>Client Type</label>
              <input className="input" value={clientType} onChange={(e) => setClientType(e.target.value)} />
            </div>
            <div className="field">
              <label>Tools (comma-separated)</label>
              <input className="input" value={toolsText} onChange={(e) => setToolsText(e.target.value)} />
            </div>
            <div className="field">
              <label>Skills (comma-separated)</label>
              <input className="input" value={skillsText} onChange={(e) => setSkillsText(e.target.value)} />
            </div>
            <div className="field">
              <label>Visual Preset</label>
              <select className="select" value={imageKey} onChange={(e) => setImageKey(e.target.value)}>
                {PROJECT_IMAGE_KEYS.map((img) => (
                  <option key={img.key} value={img.key}>
                    {img.label}
                  </option>
                ))}
              </select>
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setShowCreate(false)}>
                {strings.cancel}
              </button>
              <button type="submit" className="btn-primary" disabled={saving}>
                {saving ? 'Publishing...' : strings.publish}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
};
