import React from 'react';
import { createPortal } from 'react-dom';

const NotificationModal = ({ message, onClose }) => {
  return createPortal(
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content notification-modal" onClick={e => e.stopPropagation()}>
        <div className="notification-icon">✓</div>
        <p className="notification-message">{message}</p>
        <button className="btn btn-primary btn-block" onClick={onClose}>OK</button>
      </div>
    </div>,
    document.body   //ells createPortal() to render modal directly inside HTML <body>
    // instead of inside parent React component DOM tree. Prevents modal from being affected by parent CSS issues.
  );
};

export default NotificationModal;
