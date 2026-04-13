import { createBrowserRouter } from 'react-router-dom'
import { AuthGuard } from './auth-guard'
import DashboardLayout from '@/layouts/DashboardLayout'
import { elderMenus, familyMenus, communityMenus, volunteerMenus, adminMenus } from './menus'

import Landing from '@/pages/Landing'
import Login from '@/pages/Login'
import NotFound from '@/pages/NotFound'
import Forbidden from '@/pages/Forbidden'

import ElderDashboard from '@/pages/elder/ElderDashboard'
import ElderHealth from '@/pages/elder/ElderHealth'
import ElderMedication from '@/pages/elder/ElderMedication'
import ElderActivities from '@/pages/elder/ElderActivities'
import ElderAppointments from '@/pages/elder/ElderAppointments'

import FamilyDashboard from '@/pages/family/FamilyDashboard'
import FamilyHealth from '@/pages/family/FamilyHealth'
import FamilyMessages from '@/pages/family/FamilyMessages'
import FamilyLocation from '@/pages/family/FamilyLocation'

import CommunityDashboard from '@/pages/community/CommunityDashboard'
import CommunityNotices from '@/pages/community/CommunityNotices'
import CommunityActivities from '@/pages/community/CommunityActivities'
import CommunityElders from '@/pages/community/CommunityElders'
import CommunityTasks from '@/pages/community/CommunityTasks'
import CommunityComplaints from '@/pages/community/CommunityComplaints'
import CommunityAppointments from '@/pages/community/CommunityAppointments'
import CommunityConsults from '@/pages/community/CommunityConsults'
import CommunityVolunteers from '@/pages/community/CommunityVolunteers'

import VolunteerDashboard from '@/pages/volunteer/VolunteerDashboard'
import VolunteerTasks from '@/pages/volunteer/VolunteerTasks'
import VolunteerHours from '@/pages/volunteer/VolunteerHours'
import VolunteerReviews from '@/pages/volunteer/VolunteerReviews'

import AdminDashboard from '@/pages/admin/AdminDashboard'
import AdminUsers from '@/pages/admin/AdminUsers'
import AdminVerify from '@/pages/admin/AdminVerify'
import AdminForumReports from '@/pages/admin/AdminForumReports'
import AdminAuditLog from '@/pages/admin/AdminAuditLog'
import AdminSettings from '@/pages/admin/AdminSettings'

import ForumPage from '@/pages/common/ForumPage'
import ProfilePage from '@/pages/common/ProfilePage'


export const router = createBrowserRouter([
  { path: '/', element: <Landing /> },
  { path: '/login', element: <Login /> },
  { path: '/403', element: <Forbidden /> },

  // Elder routes
  {
    path: '/elder',
    element: (
      <AuthGuard allowedRoles={['elder']}>
        <DashboardLayout menus={elderMenus} title="长者工作台" />
      </AuthGuard>
    ),
    children: [
      { index: true, element: <ElderDashboard /> },
      { path: 'health', element: <ElderHealth /> },
      { path: 'medication', element: <ElderMedication /> },
      { path: 'activities', element: <ElderActivities /> },
      { path: 'forum', element: <ForumPage /> },
      { path: 'appointments', element: <ElderAppointments /> },
      { path: 'profile', element: <ProfilePage /> },
    ],
  },

  // Family routes
  {
    path: '/family',
    element: (
      <AuthGuard allowedRoles={['family']}>
        <DashboardLayout menus={familyMenus} title="亲属工作台" />
      </AuthGuard>
    ),
    children: [
      { index: true, element: <FamilyDashboard /> },
      { path: 'health', element: <FamilyHealth /> },
      { path: 'location', element: <FamilyLocation /> },
      { path: 'messages', element: <FamilyMessages /> },
      { path: 'forum', element: <ForumPage /> },
      { path: 'profile', element: <ProfilePage /> },
    ],
  },

  // Community routes
  {
    path: '/community',
    element: (
      <AuthGuard allowedRoles={['community']}>
        <DashboardLayout menus={communityMenus} title="社区工作台" />
      </AuthGuard>
    ),
    children: [
      { index: true, element: <CommunityDashboard /> },
      { path: 'notices', element: <CommunityNotices /> },
      { path: 'activities', element: <CommunityActivities /> },
      { path: 'elders', element: <CommunityElders /> },
      { path: 'tasks', element: <CommunityTasks /> },
      { path: 'appointments', element: <CommunityAppointments /> },
      { path: 'consults', element: <CommunityConsults /> },
      { path: 'complaints', element: <CommunityComplaints /> },
      { path: 'volunteers', element: <CommunityVolunteers /> },
    ],
  },

  // Volunteer routes
  {
    path: '/volunteer',
    element: (
      <AuthGuard allowedRoles={['volunteer']}>
        <DashboardLayout menus={volunteerMenus} title="志愿者工作台" />
      </AuthGuard>
    ),
    children: [
      { index: true, element: <VolunteerDashboard /> },
      { path: 'tasks', element: <VolunteerTasks /> },
      { path: 'my-tasks', element: <VolunteerTasks /> },
      { path: 'hours', element: <VolunteerHours /> },
      { path: 'reviews', element: <VolunteerReviews /> },
      { path: 'forum', element: <ForumPage /> },
      { path: 'profile', element: <ProfilePage /> },
    ],
  },

  // Admin routes
  {
    path: '/admin',
    element: (
      <AuthGuard allowedRoles={['admin']}>
        <DashboardLayout menus={adminMenus} title="管理员工作台" />
      </AuthGuard>
    ),
    children: [
      { index: true, element: <AdminDashboard /> },
      { path: 'users', element: <AdminUsers /> },
      { path: 'verify', element: <AdminVerify /> },
      { path: 'forum', element: <ForumPage /> },
      { path: 'reports', element: <AdminForumReports /> },
      { path: 'audit', element: <AdminAuditLog /> },
      { path: 'settings', element: <AdminSettings /> },
    ],
  },

  { path: '*', element: <NotFound /> },
])
