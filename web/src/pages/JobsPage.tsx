import React, { useState } from 'react';
import { Briefcase, Plus } from 'lucide-react';
import { useApp } from '../app/AppContext';
import { EmptyState, Modal, SectionHeader } from '../components/UiPrimitives';
import { ALL_SPECIALIZATIONS, COUNTRIES } from '../config/directory';
import { applyToJobDoc, createJobDoc, withdrawJobApplicationDoc } from '../services/firestoreService';
import type { JobListing } from '../types/models';

export const JobsPage: React.FC = () => {
  const { handle, strings, jobs, myJobApplications, currentProfile, showToast } = useApp();
  const [showCreate, setShowCreate] = useState(false);
  const [applyJob, setApplyJob] = useState<JobListing | null>(null);

  const [companyName, setCompanyName] = useState('');
  const [title, setTitle] = useState('');
  const [specialization, setSpecialization] = useState(ALL_SPECIALIZATIONS[0] ?? 'Creative Director');
  const [description, setDescription] = useState('');
  const [skillsText, setSkillsText] = useState('');
  const [country, setCountry] = useState('Remote');
  const [workMode, setWorkMode] = useState<'remote' | 'hybrid' | 'onsite'>('remote');
  const [compensation, setCompensation] = useState('');

  const [coverMessage, setCoverMessage] = useState('');
  const [portfolioUrl, setPortfolioUrl] = useState('');

  const handleCreateJob = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile) return;
    try {
      await createJobDoc(handle.db, currentProfile, {
        companyName,
        title,
        specialization,
        description,
        requiredSkills: skillsText
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean),
        country,
        workMode,
        compensationRange: compensation,
      });
      setCompanyName('');
      setTitle('');
      setDescription('');
      setSkillsText('');
      setCompensation('');
      setShowCreate(false);
      showToast('Opportunity published');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to post opportunity');
    }
  };

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!handle || !currentProfile || !applyJob) return;
    try {
      await applyToJobDoc(handle.db, applyJob, currentProfile, coverMessage, portfolioUrl);
      setCoverMessage('');
      setPortfolioUrl('');
      setApplyJob(null);
      showToast('Application submitted');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to apply');
    }
  };

  const handleWithdraw = async (appId: string) => {
    if (!handle) return;
    try {
      await withdrawJobApplicationDoc(handle.db, appId);
      showToast('Application withdrawn');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Failed to withdraw');
    }
  };

  return (
    <div className="stack">
      <SectionHeader
        title={strings.navJobs}
        subtitle={`${jobs.length} open opportunities · ${myJobApplications.length} my applications`}
        action={
          <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
            <Plus size={18} />
            {strings.postOpportunity}
          </button>
        }
      />

      {jobs.length === 0 ? (
        <EmptyState
          icon={<Briefcase size={26} />}
          title={strings.emptyTitle}
          body={strings.emptyBody}
          action={
            <button type="button" className="btn-primary" onClick={() => setShowCreate(true)}>
              <Plus size={18} />
              {strings.postOpportunity}
            </button>
          }
        />
      ) : (
        <div className="grid-2">
          {jobs.map((job) => {
            const existingApp = myJobApplications.find(
              (a) => a.jobId === job.id && a.status !== 'withdrawn',
            );
            return (
              <article key={job.id} className="card stack">
                <div className="row-between">
                  <span className="tag tag-red">{job.workMode}</span>
                  <span className="small muted">{job.country}</span>
                </div>
                <div>
                  <h2 style={{ margin: '0 0 4px', fontSize: 18, fontFamily: 'var(--vn-font-display)' }}>
                    {job.title}
                  </h2>
                  <div className="small muted">
                    {job.companyName} · {job.specialization}
                  </div>
                  <p className="small muted" style={{ margin: '8px 0 0', lineHeight: 1.55 }}>
                    {job.description}
                  </p>
                </div>
                {job.requiredSkills.length > 0 && (
                  <div className="row wrap">
                    {job.requiredSkills.map((s) => (
                      <span key={s} className="tag">
                        {s}
                      </span>
                    ))}
                  </div>
                )}
                <div className="row-between" style={{ marginTop: 'auto' }}>
                  <span className="small muted">{job.compensationRange ?? ''}</span>
                  {existingApp ? (
                    <button
                      type="button"
                      className="btn-outline"
                      onClick={() => void handleWithdraw(existingApp.id)}
                    >
                      {strings.withdraw}
                    </button>
                  ) : (
                    <button type="button" className="btn-primary" onClick={() => setApplyJob(job)}>
                      {strings.apply}
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}

      {showCreate && (
        <Modal title={strings.postOpportunity} onClose={() => setShowCreate(false)}>
          <form className="stack" onSubmit={(e) => void handleCreateJob(e)}>
            <div className="field">
              <label>Company / Studio</label>
              <input className="input" value={companyName} onChange={(e) => setCompanyName(e.target.value)} required />
            </div>
            <div className="field">
              <label>Role Title</label>
              <input className="input" value={title} onChange={(e) => setTitle(e.target.value)} required />
            </div>
            <div className="field">
              <label>Specialization</label>
              <select
                className="select"
                value={specialization}
                onChange={(e) => setSpecialization(e.target.value)}
              >
                {ALL_SPECIALIZATIONS.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Description</label>
              <textarea className="textarea" value={description} onChange={(e) => setDescription(e.target.value)} required />
            </div>
            <div className="field">
              <label>Required Skills (comma-separated)</label>
              <input className="input" value={skillsText} onChange={(e) => setSkillsText(e.target.value)} />
            </div>
            <div className="grid-2">
              <div className="field">
                <label>Country</label>
                <select className="select" value={country} onChange={(e) => setCountry(e.target.value)}>
                  <option value="Remote">Remote</option>
                  {COUNTRIES.map((c) => (
                    <option key={c} value={c}>
                      {c}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Work Mode</label>
                <select
                  className="select"
                  value={workMode}
                  onChange={(e) => setWorkMode(e.target.value as 'remote' | 'hybrid' | 'onsite')}
                >
                  <option value="remote">remote</option>
                  <option value="hybrid">hybrid</option>
                  <option value="onsite">onsite</option>
                </select>
              </div>
            </div>
            <div className="field">
              <label>Compensation Range (optional)</label>
              <input className="input" value={compensation} onChange={(e) => setCompensation(e.target.value)} />
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setShowCreate(false)}>
                {strings.cancel}
              </button>
              <button type="submit" className="btn-primary">
                {strings.publish}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {applyJob && (
        <Modal title={`Apply: ${applyJob.title}`} onClose={() => setApplyJob(null)}>
          <form className="stack" onSubmit={(e) => void handleApply(e)}>
            <div className="field">
              <label>Cover Message</label>
              <textarea
                className="textarea"
                value={coverMessage}
                onChange={(e) => setCoverMessage(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label>Portfolio URL (optional)</label>
              <input
                type="url"
                className="input"
                value={portfolioUrl}
                onChange={(e) => setPortfolioUrl(e.target.value)}
                placeholder="https://"
              />
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setApplyJob(null)}>
                {strings.cancel}
              </button>
              <button type="submit" className="btn-primary">
                Submit Application
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
};
