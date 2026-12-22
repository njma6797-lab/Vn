import React from 'react';

export const BrandMark: React.FC<{ size?: number }> = ({ size = 32 }) => (
  <img
    src="./assets/brand/vn-logo.png"
    alt="VN Digital"
    className="brand-logo"
    style={{ width: size, height: size }}
  />
);
