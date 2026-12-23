function BrandLogo({ size = 36, className = "" }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 32 32"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      aria-hidden="true"
    >
      <rect width="32" height="32" rx="8" fill="#1D4ED8" />
      <path
        d="M8.5 21.5L16 14L23.5 21.5"
        stroke="#FFFFFF"
        strokeWidth="2.5"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M11.5 13.5L16 9L20.5 13.5"
        stroke="#BFDBFE"
        strokeWidth="2.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <path
        d="M16 18.25L18.5 20.75L16 23.25L13.5 20.75L16 18.25Z"
        fill="#FFFFFF"
      />
    </svg>
  );
}

export default BrandLogo;
