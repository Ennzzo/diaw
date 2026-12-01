// selo circular da secretaria, usado no menu e no login
function Selo({ tamanho = 40 }) {
  return (
    <svg width={tamanho} height={tamanho} viewBox="0 0 48 48" aria-hidden="true" className="selo">
      <circle cx="24" cy="24" r="22" fill="none" stroke="currentColor" strokeWidth="1.2" />
      <circle cx="24" cy="24" r="17.5" fill="none" stroke="currentColor" strokeWidth="0.8" strokeDasharray="1.6 1.8" />
      <path d="M24 15.5 14.5 20l9.5 4.5 9.5-4.5-9.5-4.5Z" fill="currentColor" />
      <path
        d="M18.5 22.8v4.4c0 1.3 2.5 2.9 5.5 2.9s5.5-1.6 5.5-2.9v-4.4"
        fill="none"
        stroke="currentColor"
        strokeWidth="1.4"
      />
      <path d="M33.5 20v6" stroke="currentColor" strokeWidth="1.2" />
    </svg>
  )
}

export default Selo
