import React, { useState, useEffect, useMemo, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Search,
  RefreshCw,
  Eye,
  MapPin,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Skeleton } from '../components/ui/Skeleton';
import { ErrorState } from '../components/ui/ErrorState';
import { EmptyState } from '../components/ui/EmptyState';
import { fetchPatients } from '../services/patientService';
import type { PatientListItem } from '../types/patient';

export const PatientDirectoryPage: React.FC = () => {
  const navigate = useNavigate();

  const [patients, setPatients] = useState<PatientListItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Search & Filter & Sort & Pagination state
  const [searchQuery, setSearchQuery] = useState('');
  const [pregnancyFilter, setPregnancyFilter] = useState<string>('all');
  const [sortBy, setSortBy] = useState<'id_asc' | 'id_desc' | 'name_asc' | 'name_desc' | 'last_visit' | 'registered'>('id_desc');
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 20;

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await fetchPatients();
      setPatients(data);
    } catch (err: any) {
      setError(err?.message || 'Failed to load patient directory from backend.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  // Reset page when search or filter changes
  useEffect(() => {
    setCurrentPage(1);
  }, [searchQuery, pregnancyFilter, sortBy]);

  // Filtered & Sorted patients
  const filteredPatients = useMemo(() => {
    let result = [...patients];

    // Search query: name or patient ID
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase().trim();
      result = result.filter(
        (p) =>
          (p.name && p.name.toLowerCase().includes(q)) ||
          String(p.patient_id).includes(q) ||
          (p.state && p.state.toLowerCase().includes(q)) ||
          (p.client_patient_uuid && p.client_patient_uuid.toLowerCase().includes(q))
      );
    }

    // Pregnancy status filter
    if (pregnancyFilter !== 'all') {
      result = result.filter(
        (p) => (p.pregnancy_status || 'pregnant').toLowerCase() === pregnancyFilter.toLowerCase()
      );
    }

    // Sorting
    result.sort((a, b) => {
      if (sortBy === 'id_desc') return b.patient_id - a.patient_id;
      if (sortBy === 'id_asc') return a.patient_id - b.patient_id;
      if (sortBy === 'name_asc') return (a.name || '').localeCompare(b.name || '');
      if (sortBy === 'name_desc') return (b.name || '').localeCompare(a.name || '');
      if (sortBy === 'last_visit') {
        return (b.last_visit_date || '').localeCompare(a.last_visit_date || '');
      }
      if (sortBy === 'registered') {
        return (b.created_at || '').localeCompare(a.created_at || '');
      }
      return 0;
    });

    return result;
  }, [patients, searchQuery, pregnancyFilter, sortBy]);

  // Pagination calculation
  const totalItems = filteredPatients.length;
  const totalPages = Math.ceil(totalItems / pageSize) || 1;
  const startIndex = (currentPage - 1) * pageSize;
  const paginatedPatients = filteredPatients.slice(startIndex, startIndex + pageSize);

  const formatDate = (dateStr?: string | null) => {
    if (!dateStr) return 'N/A';
    try {
      return dateStr.substring(0, 10);
    } catch {
      return dateStr;
    }
  };

  if (error && patients.length === 0) {
    return (
      <div className="p-8">
        <ErrorState
          title="Failed to Load Patient Directory"
          message={error}
          onRetry={loadData}
        />
      </div>
    );
  }

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2 py-0.5 rounded text-[11px] font-mono uppercase tracking-wider bg-[#E6F1EF] text-[#00695c] font-semibold">
              Central PHC Registry
            </span>
            <span className="text-xs text-[#66716D] font-mono">
              {patients.length} Total Mothers
            </span>
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-[#131e1b]">
            Patient Directory
          </h1>
          <p className="text-sm text-[#66716D] mt-0.5">
            Searchable maternal health registry with full longitudinal records, visit logs, and clinical profiles.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <Button
            variant="outline"
            size="sm"
            onClick={loadData}
            disabled={loading}
            className="flex items-center gap-2 border-[#E3EAE7] text-[#252B29]"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
            Refresh Directory
          </Button>
        </div>
      </div>

      {/* Directory Table Card */}
      <Card className="p-5 bg-white border border-[#E3EAE7] shadow-sm">
        {/* Controls: Search, Filters, Sort */}
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 pb-4 border-b border-[#E3EAE7]">
          {/* Search Bar */}
          <div className="relative flex-1 max-w-md">
            <Search className="w-4 h-4 text-[#87918D] absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search by patient name, ID (e.g. 524), or state..."
              className="w-full pl-9 pr-3 py-2 text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg text-[#252B29] placeholder-[#87918D] focus:outline-none focus:ring-1 focus:ring-[#00695c]"
            />
          </div>

          {/* Filter & Sort Controls */}
          <div className="flex flex-wrap items-center gap-2.5">
            {/* Pregnancy Status Filter */}
            <select
              value={pregnancyFilter}
              onChange={(e) => setPregnancyFilter(e.target.value)}
              className="text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg px-2.5 py-2 text-[#252B29] focus:outline-none focus:ring-1 focus:ring-[#00695c]"
            >
              <option value="all">All Pregnancy Statuses</option>
              <option value="pregnant">Currently Pregnant</option>
              <option value="postpartum">Postpartum Follow-up</option>
              <option value="completed">Completed Care</option>
            </select>

            {/* Sort Selector */}
            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as any)}
              className="text-xs bg-[#F5F7F6] border border-[#E3EAE7] rounded-lg px-2.5 py-2 text-[#252B29] focus:outline-none focus:ring-1 focus:ring-[#00695c]"
            >
              <option value="id_desc">Newest ID First (#525 → #1)</option>
              <option value="id_asc">Oldest ID First (#1 → #525)</option>
              <option value="name_asc">Name (A → Z)</option>
              <option value="name_desc">Name (Z → A)</option>
              <option value="last_visit">Latest Clinical Visit</option>
              <option value="registered">Registration Date</option>
            </select>
          </div>
        </div>

        {/* Total results indicator */}
        <div className="py-2.5 flex items-center justify-between text-xs text-[#66716D]">
          <span>
            Showing <strong className="text-[#131e1b]">{totalItems > 0 ? startIndex + 1 : 0}</strong>–
            <strong className="text-[#131e1b]">{Math.min(startIndex + pageSize, totalItems)}</strong> of{' '}
            <strong className="text-[#131e1b]">{totalItems}</strong> matching mothers (Total PHC Registry: {patients.length})
          </span>
          <span className="font-mono text-[11px] text-[#87918D]">
            Page {currentPage} of {totalPages}
          </span>
        </div>

        {/* Table Content */}
        {loading ? (
          <div className="py-8 space-y-3">
            {[1, 2, 3, 4, 5, 6].map((i) => (
              <Skeleton key={i} className="h-12 w-full rounded-lg" />
            ))}
          </div>
        ) : paginatedPatients.length === 0 ? (
          <div className="py-12">
            <EmptyState
              title="No Patients Found"
              message={
                searchQuery || pregnancyFilter !== 'all'
                  ? `No patients match the search term "${searchQuery}". Try refining your filter or clear the search.`
                  : 'No patients found in the database.'
              }
            />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="border-b border-[#E3EAE7] text-[#66716D] font-semibold bg-[#FAFCFB]">
                  <th className="py-3 px-3">Patient ID</th>
                  <th className="py-3 px-3">Patient Name</th>
                  <th className="py-3 px-3">Age & State</th>
                  <th className="py-3 px-3">Pregnancy Status</th>
                  <th className="py-3 px-3">Encounters</th>
                  <th className="py-3 px-3">Latest Visit</th>
                  <th className="py-3 px-3">Registered At</th>
                  <th className="py-3 px-3 text-right">Clinical Record</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#F1F5F3]">
                {paginatedPatients.map((patient) => (
                  <tr
                    key={patient.patient_id}
                    onClick={() => navigate(`/dashboard/patients/${patient.patient_id}`)}
                    className="hover:bg-[#F9FBFA] transition-colors cursor-pointer group"
                  >
                    <td className="py-3 px-3 font-mono font-medium text-[#00695c]">
                      #{patient.patient_id}
                    </td>
                    <td className="py-3 px-3">
                      <div className="font-semibold text-[#131e1b] group-hover:text-[#00695c] transition-colors">
                        {patient.name || 'Anonymous Mother'}
                      </div>
                      {patient.client_patient_uuid && (
                        <div className="text-[10px] font-mono text-[#87918D] truncate max-w-[140px]" title={patient.client_patient_uuid}>
                          UUID: {patient.client_patient_uuid.substring(0, 8)}...
                        </div>
                      )}
                    </td>
                    <td className="py-3 px-3">
                      <div className="text-[#252B29]">
                        {patient.age ? `${patient.age} yrs` : 'Age N/A'}
                      </div>
                      <div className="text-[11px] text-[#66716D] flex items-center gap-1">
                        <MapPin className="w-3 h-3 text-[#87918D]" />
                        {patient.state || 'Unassigned'}
                      </div>
                    </td>
                    <td className="py-3 px-3">
                      <span
                        className={`inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-medium capitalize ${
                          patient.pregnancy_status === 'pregnant'
                            ? 'bg-[#E6F1EF] text-[#00695c]'
                            : patient.pregnancy_status === 'postpartum'
                            ? 'bg-[#EDE7F6] text-[#673AB7]'
                            : 'bg-[#F1F5F3] text-[#66716D]'
                        }`}
                      >
                        {patient.pregnancy_status || 'pregnant'}
                      </span>
                    </td>
                    <td className="py-3 px-3">
                      <span className="font-mono text-[11px] px-2 py-0.5 rounded bg-[#F1F5F3] text-[#252B29]">
                        {patient.total_visits || 0} {(patient.total_visits || 0) === 1 ? 'visit' : 'visits'}
                      </span>
                    </td>
                    <td className="py-3 px-3 font-mono text-[#66716D] whitespace-nowrap">
                      {formatDate(patient.last_visit_date)}
                    </td>
                    <td className="py-3 px-3 font-mono text-[#66716D] whitespace-nowrap">
                      {formatDate(patient.created_at)}
                    </td>
                    <td className="py-3 px-3 text-right whitespace-nowrap">
                      <Button
                        size="sm"
                        variant="ghost"
                        onClick={(e) => {
                          e.stopPropagation();
                          navigate(`/dashboard/patients/${patient.patient_id}`);
                        }}
                        className="text-[#00695c] hover:text-[#004f45] hover:bg-[#E6F1EF] text-xs font-semibold py-1 px-2.5"
                      >
                        <Eye className="w-3.5 h-3.5 mr-1" />
                        View Dossier →
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination Controls */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between pt-4 mt-2 border-t border-[#E3EAE7]">
            <Button
              variant="outline"
              size="sm"
              disabled={currentPage <= 1}
              onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
              className="flex items-center gap-1 text-xs border-[#E3EAE7]"
            >
              <ChevronLeft className="w-3.5 h-3.5" /> Previous
            </Button>

            <div className="flex items-center gap-1.5 text-xs text-[#66716D]">
              {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                let pageNum = i + 1;
                if (totalPages > 5 && currentPage > 3) {
                  pageNum = currentPage - 3 + i;
                  if (pageNum > totalPages) pageNum = totalPages - (4 - i);
                }
                return (
                  <button
                    key={pageNum}
                    onClick={() => setCurrentPage(pageNum)}
                    className={`w-7 h-7 rounded text-xs font-medium transition-colors ${
                      currentPage === pageNum
                        ? 'bg-[#00695c] text-white'
                        : 'text-[#66716D] hover:bg-[#F1F5F3]'
                    }`}
                  >
                    {pageNum}
                  </button>
                );
              })}
            </div>

            <Button
              variant="outline"
              size="sm"
              disabled={currentPage >= totalPages}
              onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
              className="flex items-center gap-1 text-xs border-[#E3EAE7]"
            >
              Next <ChevronRight className="w-3.5 h-3.5" />
            </Button>
          </div>
        )}
      </Card>
    </div>
  );
};
