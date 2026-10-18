import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ProtectedRoute, RoleBasedRoute } from './components/ProtectedRoute';
import Login from './pages/Login';
import OtpVerification from './pages/OtpVerification';
import AdminDashboard from './pages/AdminDashboard';
import TeacherDashboard from './pages/TeacherDashboard';
import StudentDashboard from './pages/StudentDashboard';
import ParentDashboard from './pages/ParentDashboard';
import AttendanceManager from './pages/AttendanceManager';
import MarksEntry from './pages/MarksEntry';
import ReportCardGenerator from './pages/ReportCardGenerator';
import FeeManager from './pages/FeeManager';
import ClassesManager from './pages/ClassesManager';
import TeachersManager from './pages/TeachersManager';
import StudentsManager from './pages/StudentsManager';
import TimetableManager from './pages/TimetableManager';
import ExamsManager from './pages/ExamsManager';
import BulletinBoard from './pages/BulletinBoard';

// Root controller to redirect users to their role-specific dashboard
const HomeRedirect = () => {
  const { role } = useAuth();
  if (role === 'ROLE_ADMIN') return <Navigate to="/admin" replace />;
  if (role === 'ROLE_TEACHER') return <Navigate to="/teacher" replace />;
  if (role === 'ROLE_STUDENT') return <Navigate to="/student" replace />;
  if (role === 'ROLE_PARENT') return <Navigate to="/parent" replace />;
  return <Navigate to="/login" replace />;
};

function App() {
  return (
    <Router>
      <AuthProvider>
        <Routes>
          {/* Public Routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/verify-otp" element={<OtpVerification />} />

          {/* Teacher Routes */}
          <Route 
            path="/teacher" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_TEACHER']}>
                  <TeacherDashboard />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          {/* Student Routes */}
          <Route 
            path="/student" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_STUDENT']}>
                  <StudentDashboard />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          {/* Parent Routes */}
          <Route 
            path="/parent" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_PARENT']}>
                  <ParentDashboard />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          {/* Role Protected Routing */}
          <Route 
            path="/admin" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN']}>
                  <AdminDashboard />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/classes" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN']}>
                  <ClassesManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/teachers" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN']}>
                  <TeachersManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/students" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER']}>
                  <StudentsManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/timetable" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER', 'ROLE_STUDENT', 'ROLE_PARENT']}>
                  <TimetableManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/attendance" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER']}>
                  <AttendanceManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/marks" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER']}>
                  <MarksEntry />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/reports" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER']}>
                  <ReportCardGenerator />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/fees" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN']}>
                  <FeeManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/exams" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER', 'ROLE_STUDENT', 'ROLE_PARENT']}>
                  <ExamsManager />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          <Route 
            path="/notices" 
            element={
              <ProtectedRoute>
                <RoleBasedRoute allowedRoles={['ROLE_ADMIN', 'ROLE_TEACHER', 'ROLE_STUDENT', 'ROLE_PARENT']}>
                  <BulletinBoard />
                </RoleBasedRoute>
              </ProtectedRoute>
            } 
          />

          {/* Root paths */}
          <Route path="/" element={<ProtectedRoute><HomeRedirect /></ProtectedRoute>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </Router>
  );
}

export default App;
