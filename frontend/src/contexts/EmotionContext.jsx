import { createContext, useContext, useState } from 'react'

const EmotionContext = createContext()

export const useEmotion = () => {
  const context = useContext(EmotionContext)
  if (!context) {
    throw new Error('useEmotion must be used within an EmotionProvider')
  }
  return context
}

export const EmotionProvider = ({ children }) => {
  const [currentEmotion, setCurrentEmotion] = useState(null)
  const [isOverride, setIsOverride] = useState(false)

  const updateEmotion = (emotion) => {
    setCurrentEmotion(emotion)
    setIsOverride(false)
  }

  const overrideEmotion = (emotion) => {
    setCurrentEmotion(emotion)
    setIsOverride(true)
  }

  const value = {
    currentEmotion,
    isOverride,
    updateEmotion,
    overrideEmotion
  }

  return (
    <EmotionContext.Provider value={value}>
      {children}
    </EmotionContext.Provider>
  )
}

