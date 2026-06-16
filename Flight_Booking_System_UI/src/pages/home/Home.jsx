import React, { useState } from 'react';
import { useNavigate, useLocation, useParams } from 'react-router-dom';
import Navbar from '../../components/navbar/navbar';
import Footer from '../../components/footer/Footer';
import MainPage from '../../components/mainpage/mainpage';
import Search from '../../components/Search';
import SearchResults from '../../components/SearchResults';
import BookFlightForm from '../../components/BookFlightForm';

function Home() {
  const navigate = useNavigate();
  const location = useLocation();
  const params = useParams();

  const [selectedFlight, setSelectedFlight] = useState(null);
  const [searchParams, setSearchParams] = useState(null);
  const [showResults, setShowResults] = useState(false);

  const showSearch = location.pathname === '/search';
  const showBookingForm = location.pathname.startsWith('/booking/') && params.flightId;
  const showSearchResults = !!searchParams && !showSearch && !showBookingForm;

  const handleSearchClick = () => navigate('/search');
  const handleCloseSearch = () => navigate('/');
  
  const handleSearchSubmit = (params) => {
    setSearchParams(params);
    setShowResults(true);
    navigate('/');
  };
  const handleBackToSearch = () => {
    setShowResults(false);
    setSearchParams(null);
    navigate('/search');
  };

  const handleBook = (flight) => {
    setSelectedFlight(flight);
    setShowReview(true);
  };
 

  const handleCloseBooking = () => navigate('/');

  return (
    <>
      <Navbar />
      {!showSearchResults && !showBookingForm && (
        <MainPage onSearchClick={handleSearchClick} />
      )}

      {showSearch && (
        <div className="search-modal">
          <Search onClose={handleCloseSearch} onSubmit={handleSearchSubmit} />
        </div>
      )}

      {showSearchResults && (
        <SearchResults
          from={searchParams.from}
          to={searchParams.to}
          date={searchParams.date}
          onBook={handleBook}
          onBack={handleBackToSearch}
        />
      )}

      {showBookingForm && (
        <BookFlightForm
          flightId={params.flightId}
          onClose={handleCloseBooking}
        />
      )}
      <Footer />
    </>
  );
}

export default Home;